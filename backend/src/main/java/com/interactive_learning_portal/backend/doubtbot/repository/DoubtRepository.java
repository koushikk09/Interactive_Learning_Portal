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

    // ── STUDENT: all doubts for a course ──────────────────────────────────
    List<Doubt> findByStudentIdAndCourseIdOrderByCreatedAtDesc(Long studentId, Long courseId);

    // ── STUDENT: doubts for a specific subject within a course ────────────
    List<Doubt> findByStudentIdAndCourseIdAndSubjectIdOrderByCreatedAtDesc(
            Long studentId, Long courseId, Long subjectId);

    // ── STUDENT: with optional status filter ──────────────────────────────
    @Query("""
        SELECT d FROM Doubt d
        WHERE d.studentId = :studentId
          AND d.courseId  = :courseId
          AND d.subjectId = :subjectId
          AND (:status IS NULL OR d.status = :status)
        ORDER BY d.createdAt DESC
    """)
    List<Doubt> findByStudentCourseSubjectStatus(
            @Param("studentId") Long studentId,
            @Param("courseId")  Long courseId,
            @Param("subjectId") Long subjectId,
            @Param("status")    Doubt.DoubtStatus status);

    // ── TEACHER: doubts for a subject (across all students) ───────────────
    @Query("""
        SELECT d FROM Doubt d
        WHERE d.subjectId = :subjectId
          AND d.courseId  IN :courseIds
          AND (:status IS NULL OR d.status = :status)
        ORDER BY d.createdAt DESC
    """)
    List<Doubt> findBySubjectAndCourseIds(
            @Param("subjectId")  Long subjectId,
            @Param("courseIds")  List<Long> courseIds,
            @Param("status")     Doubt.DoubtStatus status);

    // ── TEACHER: all doubts in assigned courses ────────────────────────────
    @Query("""
        SELECT d FROM Doubt d
        WHERE d.courseId IN :courseIds
          AND (:status IS NULL OR d.status = :status)
        ORDER BY d.createdAt DESC
    """)
    List<Doubt> findByCourseIds(
            @Param("courseIds") List<Long> courseIds,
            @Param("status")    Doubt.DoubtStatus status);

    // ── SINGLE doubt with attachments (detail view) ───────────────────────
    @Query("SELECT d FROM Doubt d LEFT JOIN FETCH d.attachments WHERE d.id = :id")
    Optional<Doubt> findByIdWithAttachments(@Param("id") Long id);

    // ── TEACHER student-list ──────────────────────────────────────────────
    @Query("SELECT DISTINCT d.studentId FROM Doubt d WHERE d.courseId IN :courseIds")
    List<Long> findDistinctStudentIdsByCourseIds(@Param("courseIds") List<Long> courseIds);

    // ── SCHEDULER: old resolved doubts ───────────────────────────────────
    @Query("SELECT d FROM Doubt d WHERE d.resolved = true AND d.resolvedAt < :cutoff")
    List<Doubt> findResolvedBefore(@Param("cutoff") LocalDateTime cutoff);

    // ── OPTIMIZED: unread counts per subject for student ─────────────────
    // Single round-trip replaces N per-subject COUNT queries.
    @Query("""
        SELECT d.subjectId, COUNT(r)
        FROM DoubtResponse r
        JOIN r.doubt d
        WHERE d.studentId = :studentId
          AND d.courseId  = :courseId
          AND r.responderRole = com.interactive_learning_portal.backend.doubtbot.entity.DoubtResponse.ResponderRole.TEACHER
          AND r.isRead = false
        GROUP BY d.subjectId
    """)
    List<Object[]> countUnreadPerSubjectInCourse(
            @Param("studentId") Long studentId,
            @Param("courseId")  Long courseId);
}