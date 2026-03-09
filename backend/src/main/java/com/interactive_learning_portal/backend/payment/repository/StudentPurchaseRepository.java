package com.interactive_learning_portal.backend.payment.repository;

import com.interactive_learning_portal.backend.payment.entity.StudentPurchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentPurchaseRepository extends JpaRepository<StudentPurchase, Long> {

    /**
     * THE core access-check query used by the doubt module.
     *
     * Returns true (non-empty list) if the student has an active purchase that
     * gives access to the given course, either:
     *   1. They bought that course directly, OR
     *   2. They bought a BUNDLE that contains that course (via course_bundles table)
     *
     * Usage in DoubtService:
     *   boolean hasAccess = !purchaseRepo.findActiveAccessForCourse(studentId, courseId).isEmpty();
     */
    @Query("""
           SELECT sp FROM StudentPurchase sp
           WHERE sp.student.id = :studentId
             AND sp.isActive = true
             AND (sp.expiryDate IS NULL OR sp.expiryDate > CURRENT_TIMESTAMP)
             AND (
                 sp.course.id = :courseId
                 OR EXISTS (
                     SELECT cb FROM CourseBundle cb
                     WHERE cb.bundleCourse.id = sp.course.id
                       AND cb.includedCourse.id = :courseId
                 )
             )
           """)
    List<StudentPurchase> findActiveAccessForCourse(
            @Param("studentId") Long studentId,
            @Param("courseId")  Long courseId);

    /**
     * All active purchases for a student (used to build the subject list
     * shown in the doubt-posting screen).
     */
    @Query("""
           SELECT sp FROM StudentPurchase sp
           JOIN FETCH sp.course c
           WHERE sp.student.id = :studentId
             AND sp.isActive = true
             AND (sp.expiryDate IS NULL OR sp.expiryDate > CURRENT_TIMESTAMP)
           """)
    List<StudentPurchase> findAllActiveByStudentId(@Param("studentId") Long studentId);

    /** Used by payment module to check duplicate purchase. */
    boolean existsByStudentIdAndCourseIdAndIsActiveTrue(Long studentId, Long courseId);

    List<StudentPurchase> findByStudentId(Long studentId);
}