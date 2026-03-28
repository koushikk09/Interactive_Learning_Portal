/** Author name: Emireddy Roshini
 * Repository interface for managing `Doubt` entities.
 */
package com.interactive_learning_portal.backend.doubtbot.repository;

import com.interactive_learning_portal.backend.doubtbot.entity.Doubt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public interface DoubtRepository extends JpaRepository<Doubt, Long> {

    // ─── Student: all doubts ───────────────────────────────────────────────
    List<Doubt> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    // ─── Student: doubts for one exact subject ─────────────────────────────
    List<Doubt> findByStudentIdAndSubjectIdOrderByCreatedAtDesc(Long studentId, Long subjectId);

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

    // ─── Fetch with attachments (avoids N+1 on single doubt detail) ────────
    @Query("SELECT d FROM Doubt d LEFT JOIN FETCH d.attachments WHERE d.id = :id")
    Optional<Doubt> findByIdWithAttachments(@Param("id") Long id);

    // ─── Teacher student-list panel ────────────────────────────────────────
    @Query("SELECT DISTINCT d.studentId FROM Doubt d WHERE d.subjectId IN :subjectIds")
    List<Long> findDistinctStudentIdsBySubjectIds(@Param("subjectIds") List<Long> subjectIds);

    // ─── Scheduler: auto-delete old resolved doubts ────────────────────────
    @Query("SELECT d FROM Doubt d WHERE d.resolved = true AND d.resolvedAt < :cutoff")
    List<Doubt> findResolvedBefore(@Param("cutoff") LocalDateTime cutoff);

    // ─── OPTIMIZED: single query for ALL subjects' unread counts at once ───
    // Replaces the per-subject loop that fired N COUNT queries.
    // Returns [[subjectId, count], ...] — grouped by subject in one round-trip.
    @Query("""
        SELECT d.subjectId, COUNT(r)
        FROM DoubtResponse r
        JOIN r.doubt d
        WHERE d.studentId = :studentId
          AND d.subjectId IN :subjectIds
          AND r.responderRole = com.interactive_learning_portal.backend.doubtbot.entity.DoubtResponse.ResponderRole.TEACHER
          AND r.isRead = false
        GROUP BY d.subjectId
    """)
    List<Object[]> countUnreadPerSubject(
            @Param("studentId") Long studentId,
            @Param("subjectIds") List<Long> subjectIds);

    // ─── OPTIMIZED: single query for ALL subjectIds' unread (grouped by subject name via IN list) ─
    // Kept for backward compatibility in DoubtService.getStudentSubjectDropdown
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