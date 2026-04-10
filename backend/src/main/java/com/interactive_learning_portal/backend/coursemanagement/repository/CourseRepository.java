package com.interactive_learning_portal.backend.coursemanagement.repository;

import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findBySubjectId(Long subjectId);

    List<Course> findByCourseTypeId(Long courseTypeId);
    List<Course> findByExamIdAndCourseTypeId(Long examId, Long courseTypeId);
    List<Course> findByTeacherId(Long teacherId);
    List<Course> findByExamId(Long examId);
    @Query("""
        SELECT DISTINCT c FROM Course c
        JOIN StudentPurchase sp ON sp.course.id = c.id
        WHERE sp.student.id = :studentId
          AND sp.isActive = true
          AND (sp.expiryDate IS NULL OR sp.expiryDate > CURRENT_TIMESTAMP)
          AND c.isActive = true
          AND c.isDeleted = false
        ORDER BY c.title
    """)
    List<Course> findActiveCoursesByStudentId(@Param("studentId") Long studentId);

    @Query("""
        SELECT DISTINCT c FROM Course c
        WHERE c.teacher.id = :teacherId
          AND c.isActive = true
          AND c.isDeleted = false
        ORDER BY c.title
    """)
    List<Course> findActiveCoursesByTeacherId(@Param("teacherId") Long teacherId);

    @Query("""
        SELECT c.subject.id FROM Course c
        WHERE c.id = :courseId
          AND c.subject IS NOT NULL
    """)
    Long findSubjectIdByCourseId(@Param("courseId") Long courseId);

    @Query(value = """
        SELECT c.* FROM courses c
        JOIN course_bundles cb ON cb.bundle_course_id = c.id
        WHERE cb.included_course_id = :childCourseId
          AND c.is_deleted = false
    """, nativeQuery = true)
    List<Course> findBundleCoursesByChildCourse(@Param("childCourseId") Long childCourseId);

    // Get teacher ID from course
    @Query("SELECT c.teacher.id FROM Course c WHERE c.id = :courseId")
    Long findTeacherIdByCourseId(@Param("courseId") Long courseId);
    List<Course> findByCourseTypeIdAndIsDeletedFalse(Long courseTypeId);
}