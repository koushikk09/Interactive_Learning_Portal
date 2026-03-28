package com.interactive_learning_portal.backend.payment.repository;

import com.interactive_learning_portal.backend.payment.entity.StudentPurchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentPurchaseRepository extends JpaRepository<StudentPurchase, Long> {

    // =========================================================
    // SUBJECT ACCESS QUERIES
    // Used by: DoubtService.getAccessibleSubjectIds()
    //          DoubtService.hasAccessToSubject()
    //
    // OLD schema: sp → purchase_plans (plan_id) → courses (course_id)
    // NEW schema: sp → courses (course_id) directly  ← FIXED
    // =========================================================

    /**
     * CASE 1: Direct single-subject course purchases.
     * e.g. student bought "JEE Maths Video Course" which has subject_id = 3.
     *
     * OLD (broken — purchase_plans no longer exists):
     *   JOIN purchase_plans pp ON pp.id = sp.plan_id
     *   JOIN courses c         ON c.id  = pp.course_id
     *
     * NEW (fixed — course_id is directly on student_purchases):
     *   JOIN courses c ON c.id = sp.course_id
     */
    @Query(value = """
        SELECT DISTINCT c.subject_id
        FROM student_purchases sp
        JOIN courses c ON c.id = sp.course_id
        WHERE sp.student_id = :studentId
          AND sp.is_active   = true
          AND (sp.expiry_date IS NULL OR sp.expiry_date > NOW())
          AND c.subject_id IS NOT NULL
    """, nativeQuery = true)
    List<Long> findDirectSubjectIdsByStudentId(@Param("studentId") Long studentId);

    /**
     * CASE 2: Bundle course purchases — expand via course_bundles.
     * e.g. student bought "JEE Full Course" (subject_id = NULL on bundle).
     * course_bundles links it to child courses (Physics, Chemistry, Maths).
     *
     * OLD (broken):
     *   JOIN purchase_plans pp    ON pp.id              = sp.plan_id
     *   JOIN courses bundle_c     ON bundle_c.id         = pp.course_id
     *
     * NEW (fixed):
     *   JOIN courses bundle_c ON bundle_c.id = sp.course_id
     */
    @Query(value = """
        SELECT DISTINCT child.subject_id
        FROM student_purchases sp
        JOIN courses bundle_c  ON bundle_c.id         = sp.course_id
        JOIN course_bundles cb ON cb.bundle_course_id = bundle_c.id
        JOIN courses child     ON child.id            = cb.included_course_id
        WHERE sp.student_id = :studentId
          AND sp.is_active   = true
          AND (sp.expiry_date IS NULL OR sp.expiry_date > NOW())
          AND bundle_c.subject_id IS NULL
          AND child.subject_id IS NOT NULL
    """, nativeQuery = true)
    List<Long> findBundleSubjectIdsByStudentId(@Param("studentId") Long studentId);

    /**
     * Access check — direct single-subject course.
     * Used by: DoubtService.hasAccessToSubject()
     *
     * OLD (broken): JOIN purchase_plans pp → courses c via pp.course_id
     * NEW (fixed):  JOIN courses c ON c.id = sp.course_id
     */
    @Query(value = """
        SELECT COUNT(*) > 0
        FROM student_purchases sp
        JOIN courses c ON c.id = sp.course_id
        WHERE sp.student_id = :studentId
          AND c.subject_id  = :subjectId
          AND sp.is_active  = true
          AND (sp.expiry_date IS NULL OR sp.expiry_date > NOW())
    """, nativeQuery = true)
    Long hasDirectAccessToSubject(
            @Param("studentId") Long studentId,
            @Param("subjectId") Long subjectId);

    /**
     * Access check — via bundle course.
     * Used by: DoubtService.hasAccessToSubject()
     *
     * OLD (broken): JOIN purchase_plans pp → courses bundle_c via pp.course_id
     * NEW (fixed):  JOIN courses bundle_c ON bundle_c.id = sp.course_id
     */
    @Query(value = """
        SELECT COUNT(*) > 0
        FROM student_purchases sp
        JOIN courses bundle_c  ON bundle_c.id         = sp.course_id
        JOIN course_bundles cb ON cb.bundle_course_id = bundle_c.id
        JOIN courses child     ON child.id            = cb.included_course_id
        WHERE sp.student_id    = :studentId
          AND child.subject_id = :subjectId
          AND sp.is_active     = true
          AND (sp.expiry_date IS NULL OR sp.expiry_date > NOW())
          AND bundle_c.subject_id IS NULL
    """, nativeQuery = true)
    Long hasBundleAccessToSubject(
            @Param("studentId") Long studentId,
            @Param("subjectId") Long subjectId);

    // =========================================================
    // PAYMENT MODULE QUERIES
    // =========================================================

    /**
     * Check if student already has an active purchase for a course.
     * Used by: PaymentService.createOrder() — prevents duplicate purchases.
     */
    @Query(value = """
        SELECT COUNT(*) > 0
        FROM student_purchases sp
        WHERE sp.student_id = :studentId
          AND sp.course_id  = :courseId
          AND sp.is_active  = true
          AND (sp.expiry_date IS NULL OR sp.expiry_date > NOW())
    """, nativeQuery = true)
    Long hasActivePurchaseForCourse(
            @Param("studentId") Long studentId,
            @Param("courseId") Long courseId);

    /**
     * All active purchases for a student (student dashboard).
     */
    @Query("""
    SELECT sp FROM StudentPurchase sp
    JOIN FETCH sp.course c
    WHERE sp.student.id = :studentId
      AND sp.isActive = true
      AND (sp.expiryDate IS NULL OR sp.expiryDate > CURRENT_TIMESTAMP)
    ORDER BY sp.purchaseDate DESC
""")
    List<StudentPurchase> findActivePurchasesWithCourse(@Param("studentId") Long studentId);

    /**
     * Find a purchase by its PaymentOrder ID (invoice lookup).
     */
    Optional<StudentPurchase> findByOrderId(Long orderId);

    /**
     * Full purchase history for a student, newest first.
     */
    List<StudentPurchase> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    /**
     * Parent view: active purchases for a list of student IDs.
     * Used by: PaymentService.getChildPurchasesForParent()
     */
    @Query("""
        SELECT sp FROM StudentPurchase sp
        JOIN FETCH sp.course
        JOIN FETCH sp.student
        WHERE sp.student.id IN :studentIds
          AND sp.isActive = true
        ORDER BY sp.purchaseDate DESC
    """)
    List<StudentPurchase> findActiveByStudentIds(@Param("studentIds") List<Long> studentIds);

    /**
     * Parent view: all purchases (active + expired) for a list of students.
     */
    @Query("""
        SELECT sp FROM StudentPurchase sp
        JOIN FETCH sp.course
        JOIN FETCH sp.student
        WHERE sp.student.id IN :studentIds
        ORDER BY sp.purchaseDate DESC
    """)
    List<StudentPurchase> findAllByStudentIds(@Param("studentIds") List<Long> studentIds);
}