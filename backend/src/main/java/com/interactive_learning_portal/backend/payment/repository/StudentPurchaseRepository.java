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
     * CASE 1: Direct single-subject course purchases.
     * e.g. "JEE Maths Video Course" has subject_id = 3 on the course row.
     */
    @Query(value = """
        SELECT DISTINCT c.subject_id
        FROM student_purchases sp
        JOIN purchase_plans pp ON pp.id = sp.plan_id
        JOIN courses c         ON c.id  = pp.course_id
        WHERE sp.student_id = :studentId
          AND sp.is_active   = true
          AND (sp.expiry_date IS NULL OR sp.expiry_date > NOW())
          AND c.subject_id IS NOT NULL
    """, nativeQuery = true)
    List<Long> findDirectSubjectIdsByStudentId(@Param("studentId") Long studentId);

    /**
     * CASE 2: Bundle course purchases — expand via course_bundles table.
     * e.g. "JEE Full Course" has subject_id = NULL on the course row.
     * course_bundles links it to child courses (Physics, Chemistry, Maths).
     */
    @Query(value = """
        SELECT DISTINCT child.subject_id
        FROM student_purchases sp
        JOIN purchase_plans pp    ON pp.id              = sp.plan_id
        JOIN courses bundle_c     ON bundle_c.id         = pp.course_id
        JOIN course_bundles cb    ON cb.bundle_course_id = bundle_c.id
        JOIN courses child        ON child.id            = cb.included_course_id
        WHERE sp.student_id = :studentId
          AND sp.is_active   = true
          AND (sp.expiry_date IS NULL OR sp.expiry_date > NOW())
          AND bundle_c.subject_id IS NULL
          AND child.subject_id IS NOT NULL
    """, nativeQuery = true)
    List<Long> findBundleSubjectIdsByStudentId(@Param("studentId") Long studentId);

    /**
     * Access check — direct single-subject course.
     */
    @Query(value = """
        SELECT COUNT(*) > 0
        FROM student_purchases sp
        JOIN purchase_plans pp ON pp.id = sp.plan_id
        JOIN courses c         ON c.id  = pp.course_id
        WHERE sp.student_id = :studentId
          AND c.subject_id  = :subjectId
          AND sp.is_active  = true
          AND (sp.expiry_date IS NULL OR sp.expiry_date > NOW())
    """, nativeQuery = true)
    boolean hasDirectAccessToSubject(
            @Param("studentId") Long studentId,
            @Param("subjectId") Long subjectId);

    /**
     * Access check — via bundle course.
     */
    @Query(value = """
        SELECT COUNT(*) > 0
        FROM student_purchases sp
        JOIN purchase_plans pp  ON pp.id              = sp.plan_id
        JOIN courses bundle_c   ON bundle_c.id         = pp.course_id
        JOIN course_bundles cb  ON cb.bundle_course_id = bundle_c.id
        JOIN courses child      ON child.id            = cb.included_course_id
        WHERE sp.student_id    = :studentId
          AND child.subject_id = :subjectId
          AND sp.is_active     = true
          AND (sp.expiry_date IS NULL OR sp.expiry_date > NOW())
          AND bundle_c.subject_id IS NULL
    """, nativeQuery = true)
    boolean hasBundleAccessToSubject(
            @Param("studentId") Long studentId,
            @Param("subjectId") Long subjectId);
}