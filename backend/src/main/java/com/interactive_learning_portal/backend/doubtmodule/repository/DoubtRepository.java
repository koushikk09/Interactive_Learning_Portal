package com.interactive_learning_portal.backend.doubtmodule.repository;

import com.interactive_learning_portal.backend.doubtmodule.entity.Doubt;
import com.interactive_learning_portal.backend.doubtmodule.entity.DoubtStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoubtRepository extends JpaRepository<Doubt, Long> {

    /** All active doubts by a student, newest first */
    List<Doubt> findByStudentIdAndIsActiveTrueOrderByCreatedAtDesc(Long studentId);

    /** Student's doubts filtered by subject name (handles cross-exam dedup) */
    @Query("""
           SELECT d FROM Doubt d
           JOIN d.subject s
           WHERE d.student.id = :studentId
             AND d.isActive = true
             AND LOWER(s.name) = LOWER(:subjectName)
           ORDER BY d.createdAt DESC
           """)
    List<Doubt> findByStudentIdAndSubjectName(
            @Param("studentId")    Long studentId,
            @Param("subjectName")  String subjectName);

    /**
     * Teacher: all doubts in a subject name (optionally filtered by status).
     * Uses name-based match so Physics doubts across JEE + NEET both appear.
     */
    @Query("""
           SELECT d FROM Doubt d
           JOIN d.subject s
           WHERE d.isActive = true
             AND LOWER(s.name) = LOWER(:subjectName)
             AND (:status IS NULL OR d.status = :status)
           ORDER BY d.createdAt DESC
           """)
    List<Doubt> findBySubjectName(
            @Param("subjectName") String subjectName,
            @Param("status")      DoubtStatus status);

    /**
     * Teacher: doubts by a specific student in a subject
     */
    @Query("""
           SELECT d FROM Doubt d
           JOIN d.subject s
           WHERE d.student.id = :studentId
             AND d.isActive = true
             AND LOWER(s.name) = LOWER(:subjectName)
           ORDER BY d.createdAt DESC
           """)
    List<Doubt> findByStudentIdAndSubjectNameForTeacher(
            @Param("studentId")   Long studentId,
            @Param("subjectName") String subjectName);

    /** Fetch doubt with all relationships for detail view */
    @Query("""
           SELECT d FROM Doubt d
           LEFT JOIN FETCH d.attachments
           LEFT JOIN FETCH d.responses r
           LEFT JOIN FETCH r.attachments
           WHERE d.id = :id AND d.isActive = true
           """)
    Optional<Doubt> findByIdWithDetails(@Param("id") Long id);

    /** Count unread teacher responses across all a student's doubts */
    @Query("""
           SELECT COUNT(r) FROM DoubtResponse r
           JOIN r.doubt d
           WHERE d.student.id = :studentId
             AND d.isActive = true
             AND r.responderRole = com.interactive_learning_portal.backend.doubtmodule.entity.ResponderRole.TEACHER
             AND r.isRead = false
           """)
    Long countUnreadResponsesForStudent(@Param("studentId") Long studentId);

    /**
     * Distinct students who have raised doubts in a subject.
     * Teacher uses this to build the student-list panel.
     * Returns [studentId, fullName, doubtCount]
     */
    @Query("""
           SELECT d.student.id, d.student.user.fullName, COUNT(d)
           FROM Doubt d
           JOIN d.subject s
           WHERE d.isActive = true
             AND LOWER(s.name) = LOWER(:subjectName)
           GROUP BY d.student.id, d.student.user.fullName
           """)
    List<Object[]> findStudentSummaryBySubjectName(@Param("subjectName") String subjectName);
}