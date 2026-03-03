package com.interactive_learning_portal.backend.doubtbot.repository;

import com.interactive_learning_portal.backend.doubtbot.entity.Doubt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoubtRepository extends JpaRepository<Doubt, Long> {

    // ── Student queries ─────────────────────────────────────────────────────

    List<Doubt> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<Doubt> findByStudentIdAndSubjectIdOrderByCreatedAtDesc(Long studentId, Long subjectId);

    // ── Subject queries (teacher view) ──────────────────────────────────────

    List<Doubt> findBySubjectIdOrderByCreatedAtDesc(Long subjectId);

    List<Doubt> findBySubjectIdAndStatusOrderByCreatedAtDesc(
            Long subjectId, Doubt.DoubtStatus status);

    // ── Detail fetch with attachments (avoids N+1) ──────────────────────────

    @Query("SELECT d FROM Doubt d " +
            "LEFT JOIN FETCH d.attachments " +
            "WHERE d.id = :doubtId")
    Optional<Doubt> findByIdWithDetails(@Param("doubtId") Long doubtId);

    // ── Analytics ───────────────────────────────────────────────────────────

    @Query("SELECT DISTINCT d.studentId FROM Doubt d WHERE d.subjectId = :subjectId")
    List<Long> findDistinctStudentIdsBySubjectId(@Param("subjectId") Long subjectId);

    // Count unread responses for a student (across all subjects)
    @Query("SELECT COUNT(dr) FROM DoubtResponse dr " +
            "JOIN dr.doubt d " +
            "WHERE d.studentId = :studentId AND dr.isRead = false")
    Long countUnreadResponsesByStudentId(@Param("studentId") Long studentId);

    // Count unread responses for a student filtered by subject
    @Query("SELECT COUNT(dr) FROM DoubtResponse dr " +
            "JOIN dr.doubt d " +
            "WHERE d.studentId = :studentId " +
            "AND d.subjectId = :subjectId " +
            "AND dr.isRead = false")
    Long countUnreadResponsesByStudentIdAndSubjectId(
            @Param("studentId") Long studentId,
            @Param("subjectId") Long subjectId);
}