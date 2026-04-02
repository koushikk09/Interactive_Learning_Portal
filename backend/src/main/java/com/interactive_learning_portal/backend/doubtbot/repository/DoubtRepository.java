package com.interactive_learning_portal.backend.doubtbot.repository;

import com.interactive_learning_portal.backend.doubtbot.entity.Doubt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DoubtRepository extends JpaRepository<Doubt, Long> {

    // Student queries with pagination
    @Query("""
        SELECT d FROM Doubt d
        WHERE d.studentId = :studentId
        ORDER BY d.createdAt DESC
    """)
    Page<Doubt> findByStudentIdWithPagination(@Param("studentId") Long studentId, Pageable pageable);

    // Student doubts by course
    @Query("""
        SELECT d FROM Doubt d
        WHERE d.studentId = :studentId
          AND d.courseId = :courseId
        ORDER BY d.createdAt DESC
    """)
    Page<Doubt> findByStudentIdAndCourseId(@Param("studentId") Long studentId,
                                           @Param("courseId") Long courseId,
                                           Pageable pageable);

    // Student doubts by course and subject
    @Query("""
        SELECT d FROM Doubt d
        WHERE d.studentId = :studentId
          AND d.courseId = :courseId
          AND d.subjectId = :subjectId
        ORDER BY d.createdAt DESC
    """)
    Page<Doubt> findByStudentIdAndCourseIdAndSubjectId(@Param("studentId") Long studentId,
                                                       @Param("courseId") Long courseId,
                                                       @Param("subjectId") Long subjectId,
                                                       Pageable pageable);

    // Teacher queries - only assigned courses
    @Query("""
        SELECT d FROM Doubt d
        WHERE d.teacherId = :teacherId
        ORDER BY d.createdAt DESC
    """)
    Page<Doubt> findByTeacherId(@Param("teacherId") Long teacherId, Pageable pageable);

    @Query("""
        SELECT d FROM Doubt d
        WHERE d.teacherId = :teacherId
          AND d.courseId = :courseId
        ORDER BY d.createdAt DESC
    """)
    Page<Doubt> findByTeacherIdAndCourseId(@Param("teacherId") Long teacherId,
                                           @Param("courseId") Long courseId,
                                           Pageable pageable);

    @Query("""
        SELECT d FROM Doubt d
        WHERE d.teacherId = :teacherId
          AND d.courseId = :courseId
          AND d.subjectId = :subjectId
        ORDER BY d.createdAt DESC
    """)
    Page<Doubt> findByTeacherIdAndCourseIdAndSubjectId(@Param("teacherId") Long teacherId,
                                                       @Param("courseId") Long courseId,
                                                       @Param("subjectId") Long subjectId,
                                                       Pageable pageable);

    // Dynamic search with multiple filters
    @Query("""
        SELECT d FROM Doubt d
        WHERE (:studentId IS NULL OR d.studentId = :studentId)
          AND (:teacherId IS NULL OR d.teacherId = :teacherId)
          AND (:courseId IS NULL OR d.courseId = :courseId)
          AND (:subjectId IS NULL OR d.subjectId = :subjectId)
          AND (:status IS NULL OR d.status = :status)
          AND (:searchTerm IS NULL OR 
               LOWER(d.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
               LOWER(d.questionText) LIKE LOWER(CONCAT('%', :searchTerm, '%')))
          AND (:dateFrom IS NULL OR d.createdAt >= :dateFrom)
          AND (:dateTo IS NULL OR d.createdAt <= :dateTo)
        ORDER BY d.createdAt DESC
    """)
    Page<Doubt> searchDoubts(@Param("studentId") Long studentId,
                             @Param("teacherId") Long teacherId,
                             @Param("courseId") Long courseId,
                             @Param("subjectId") Long subjectId,
                             @Param("status") Doubt.DoubtStatus status,
                             @Param("searchTerm") String searchTerm,
                             @Param("dateFrom") LocalDateTime dateFrom,
                             @Param("dateTo") LocalDateTime dateTo,
                             Pageable pageable);

    // Live search for title (for dynamic suggestions)
// Live search for title (for dynamic suggestions)
    @Query("""
    SELECT d.id, d.title, d.createdAt
    FROM Doubt d
    WHERE (:studentId IS NULL OR d.studentId = :studentId)
      AND (:teacherId IS NULL OR d.teacherId = :teacherId)
      AND LOWER(d.title) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
    ORDER BY d.createdAt DESC
""")
    List<Object[]> searchByTitle(@Param("studentId") Long studentId,
                                 @Param("teacherId") Long teacherId,
                                 @Param("searchTerm") String searchTerm,
                                 Pageable pageable);  // Add Pageable parameter

    // Count unread teacher responses per course
    @Query("""
        SELECT d.courseId, COUNT(r)
        FROM DoubtResponse r
        JOIN r.doubt d
        WHERE d.studentId = :studentId
          AND d.courseId IN :courseIds
          AND r.responderRole = 'TEACHER'
          AND r.isRead = false
        GROUP BY d.courseId
    """)
    List<Object[]> countUnreadPerCourse(@Param("studentId") Long studentId,
                                        @Param("courseIds") List<Long> courseIds);

    // Auto-delete resolved doubts after 7 days
    @Modifying
    @Transactional
    @Query("DELETE FROM Doubt d WHERE d.resolved = true AND d.resolvedAt < :cutoff")
    int deleteResolvedBefore(@Param("cutoff") LocalDateTime cutoff);

    // Additional useful queries for performance

    // Get doubts by status for a student
    @Query("""
        SELECT d FROM Doubt d
        WHERE d.studentId = :studentId
          AND d.status = :status
        ORDER BY d.createdAt DESC
    """)
    Page<Doubt> findByStudentIdAndStatus(@Param("studentId") Long studentId,
                                         @Param("status") Doubt.DoubtStatus status,
                                         Pageable pageable);

    // Get doubts by status for a teacher
    @Query("""
        SELECT d FROM Doubt d
        WHERE d.teacherId = :teacherId
          AND d.status = :status
        ORDER BY d.createdAt DESC
    """)
    Page<Doubt> findByTeacherIdAndStatus(@Param("teacherId") Long teacherId,
                                         @Param("status") Doubt.DoubtStatus status,
                                         Pageable pageable);

    // Get all courses that have doubts for a student (for dropdown)
    @Query("""
        SELECT DISTINCT d.courseId FROM Doubt d
        WHERE d.studentId = :studentId
          AND d.courseId IS NOT NULL
        ORDER BY d.courseId
    """)
    List<Long> findDistinctCourseIdsByStudentId(@Param("studentId") Long studentId);

    // Get all courses that have doubts for a teacher
    @Query("""
        SELECT DISTINCT d.courseId FROM Doubt d
        WHERE d.teacherId = :teacherId
          AND d.courseId IS NOT NULL
        ORDER BY d.courseId
    """)
    List<Long> findDistinctCourseIdsByTeacherId(@Param("teacherId") Long teacherId);

    // Count total doubts by status for dashboard
    @Query("""
        SELECT d.status, COUNT(d) FROM Doubt d
        WHERE (:studentId IS NULL OR d.studentId = :studentId)
          AND (:teacherId IS NULL OR d.teacherId = :teacherId)
        GROUP BY d.status
    """)
    List<Object[]> countByStatus(@Param("studentId") Long studentId,
                                 @Param("teacherId") Long teacherId);
}