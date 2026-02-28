package com.interactive_learning_portal.backend.doubtbot.repository;

import com.interactive_learning_portal.backend.doubtbot.entity.Doubt;
import com.interactive_learning_portal.backend.doubtbot.entity.DoubtStatus;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoubtRepository extends JpaRepository<Doubt, Long> {

    // 🔹 Find all doubts by student
    List<Doubt> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    // 🔹 Find doubts by student & subject
    List<Doubt> findByStudentIdAndSubjectIdOrderByCreatedAtDesc(Long studentId, Long subjectId);

    // 🔹 Find doubts by subject (for teacher dashboard)
    List<Doubt> findBySubjectIdOrderByCreatedAtDesc(Long subjectId);

    // 🔹 Find doubts by subject & status
    List<Doubt> findBySubjectIdAndStatusOrderByCreatedAtDesc(Long subjectId, DoubtStatus status);

    // 🔹 Fetch doubt with student, subject, attachments
    @Query("""
        SELECT d FROM Doubt d
        LEFT JOIN FETCH d.student s
        LEFT JOIN FETCH s.user
        LEFT JOIN FETCH d.subject
        LEFT JOIN FETCH d.attachments
        WHERE d.id = :doubtId
    """)
    Optional<Doubt> findByIdWithDetails(@Param("doubtId") Long doubtId);

    // 🔹 Get unique student IDs who asked doubts in a subject
    @Query("""
        SELECT DISTINCT d.student.id
        FROM Doubt d
        WHERE d.subject.id = :subjectId
    """)
    List<Long> findDistinctStudentIdsBySubjectId(@Param("subjectId") Long subjectId);

    // 🔹 Count total doubts by student
    Long countByStudentId(Long studentId);

    // 🔹 Count open doubts by student
    Long countByStudentIdAndStatus(Long studentId, DoubtStatus status);
}