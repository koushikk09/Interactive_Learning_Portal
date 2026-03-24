/**
 * Repository interface for managing `Doubt` entities.
 *
 * Extends `JpaRepository` to provide standard CRUD operations, plus
 * custom queries for student and teacher views, notifications, and
 * scheduler tasks.
 *
 * Key query categories:
 *
 * 1. Student-specific queries:
 *    - `findByStudentIdOrderByCreatedAtDesc(Long studentId)`:
 *      Returns all doubts created by a student, most recent first.
 *
 *    - `findByStudentIdAndSubjectIdOrderByCreatedAtDesc(Long studentId, Long subjectId)`:
 *      Returns doubts for one exact subject for a student.
 *
 *    - `findByStudentIdAndSubjectIdIn(Long studentId, List<Long> subjectIds)`:
 *      Groups multiple subject IDs under one name (e.g., "Mathematics" → JEE + EAMCET Maths)
 *      and fetches all related doubts for the student.
 *
 * 2. Teacher-specific queries:
 *    - `findBySubjectIdAndStatusOrderByCreatedAtDesc(Long subjectId, Doubt.DoubtStatus status)`:
 *      Fetch doubts by subject and status (OPEN/RESPONDED/RESOLVED).
 *
 *    - `findBySubjectIdOrderByCreatedAtDesc(Long subjectId)`:
 *      Fetch all doubts for a subject.
 *
 *    - `findBySubjectIdInOrderByCreatedAtDesc(List<Long> subjectIds)`:
 *      Fetch doubts across multiple subject IDs (e.g., grouped subjects).
 *
 *    - `findBySubjectIdInAndStatusOrderByCreatedAtDesc(List<Long> subjectIds, Doubt.DoubtStatus status)`:
 *      Same as above but filtered by status.
 *
 * 3. Fetch with attachments:
 *    - `findByIdWithAttachments(Long id)`:
 *      Fetch a doubt with all attachments using LEFT JOIN FETCH to avoid N+1 problem.
 *
 * 4. Teacher student-list panel:
 *    - `findDistinctStudentIdsBySubjectIds(List<Long> subjectIds)`:
 *      Returns distinct student IDs who have doubts in the given subjects.
 *
 * 5. Scheduler tasks:
 *    - `findResolvedBefore(LocalDateTime cutoff)`:
 *      Fetch resolved doubts older than cutoff date for auto-deletion.
 *
 * 6. Unread notification counts:
 *    - `countUnreadTeacherResponsesByStudentAndSubjects(Long studentId, List<Long> subjectIds)`:
 *      Counts unread teacher responses for a student across specified subjects.
 *
 * Usage:
 * - Supports student and teacher dashboards, notifications, grouping by subject,
 *   attachment loading optimization, and scheduled cleanup of old doubts.
 */

package com.interactive_learning_portal.backend.doubtbot.repository;

import com.interactive_learning_portal.backend.doubtbot.entity.Doubt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoubtRepository extends JpaRepository<Doubt, Long> {

    // ─── Student: all doubts ───────────────────────────────────────────────
    List<Doubt> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    // ─── Student: doubts for one exact subject ─────────────────────────────
    List<Doubt> findByStudentIdAndSubjectIdOrderByCreatedAtDesc(Long studentId, Long subjectId);

    /**
     * Student clicks "Mathematics" → groups JEE Maths + EAMCET Maths together.
     * subjectIds list comes from SubjectRepository.findByName("Mathematics").
     */
    @Query("""
        SELECT d FROM Doubt d
        WHERE d.studentId = :studentId
          AND d.subjectId IN :subjectIds
        ORDER BY d.createdAt DESC
    """)
    List<Doubt> findByStudentIdAndSubjectIdIn(
            @Param("studentId") Long studentId,
            @Param("subjectIds") List<Long> subjectIds);

    // ─── Teacher: doubts for one exact subject ─────────────────────────────
    List<Doubt> findBySubjectIdAndStatusOrderByCreatedAtDesc(Long subjectId, Doubt.DoubtStatus status);

    List<Doubt> findBySubjectIdOrderByCreatedAtDesc(Long subjectId);

    /**
     * Teacher selects "Mathematics" sidebar item → all maths doubts across ALL exams.
     */
    @Query("""
        SELECT d FROM Doubt d
        WHERE d.subjectId IN :subjectIds
        ORDER BY d.createdAt DESC
    """)
    List<Doubt> findBySubjectIdInOrderByCreatedAtDesc(@Param("subjectIds") List<Long> subjectIds);

    @Query("""
        SELECT d FROM Doubt d
        WHERE d.subjectId IN :subjectIds
          AND d.status = :status
        ORDER BY d.createdAt DESC
    """)
    List<Doubt> findBySubjectIdInAndStatusOrderByCreatedAtDesc(
            @Param("subjectIds") List<Long> subjectIds,
            @Param("status") Doubt.DoubtStatus status);

    // ─── Fetch with attachments (avoids N+1) ──────────────────────────────
    @Query("SELECT d FROM Doubt d LEFT JOIN FETCH d.attachments WHERE d.id = :id")
    Optional<Doubt> findByIdWithAttachments(@Param("id") Long id);

    // ─── Teacher student-list panel ────────────────────────────────────────
    @Query("SELECT DISTINCT d.studentId FROM Doubt d WHERE d.subjectId IN :subjectIds")
    List<Long> findDistinctStudentIdsBySubjectIds(@Param("subjectIds") List<Long> subjectIds);

    // ─── Scheduler: auto-delete old resolved doubts ────────────────────────
    @Query("SELECT d FROM Doubt d WHERE d.resolved = true AND d.resolvedAt < :cutoff")
    List<Doubt> findResolvedBefore(@Param("cutoff") LocalDateTime cutoff);

    // ─── Unread notification badge counts ─────────────────────────────────
    @Query("""
        SELECT COUNT(r) FROM DoubtResponse r
        JOIN r.doubt d
        WHERE d.studentId = :studentId
          AND d.subjectId IN :subjectIds
          AND r.responderRole = com.interactive_learning_portal.backend.doubtbot.entity.DoubtResponse.ResponderRole.TEACHER
          AND r.isRead = false
    """)
    Long countUnreadTeacherResponsesByStudentAndSubjects(
            @Param("studentId") Long studentId,
            @Param("subjectIds") List<Long> subjectIds);
}