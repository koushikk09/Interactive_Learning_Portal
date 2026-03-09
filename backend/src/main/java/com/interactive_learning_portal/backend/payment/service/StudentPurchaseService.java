package com.interactive_learning_portal.backend.payment.service;

import com.interactive_learning_portal.backend.authnotes.entity.Student;
import com.interactive_learning_portal.backend.authnotes.repository.StudentRepository;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import com.interactive_learning_portal.backend.coursemanagement.entity.CourseBundle;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseBundleRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;
import com.interactive_learning_portal.backend.payment.entity.StudentPurchase;
import com.interactive_learning_portal.backend.payment.repository.StudentPurchaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentPurchaseService {

    private final StudentPurchaseRepository purchaseRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final CourseBundleRepository bundleRepository;

    /**
     * Called by the payment module after Razorpay signature is verified.
     *
     * Saves one StudentPurchase row for the bought course.
     * validityDays = null means lifetime (expiryDate will be null).
     *
     * The doubt module's access check (findActiveAccessForCourse JPQL) then
     * automatically allows the student into all bundle-included courses —
     * no extra rows needed here.
     */
    @Transactional
    public StudentPurchase activatePurchase(Long studentId,
                                            Long courseId,
                                            String razorpayPaymentId,
                                            Double amountPaid,
                                            Integer validityDays) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found: " + studentId));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found: " + courseId));

        // Prevent duplicate activation
        if (purchaseRepository.existsByStudentIdAndCourseIdAndIsActiveTrue(studentId, courseId)) {
            throw new RuntimeException("Student has already purchased this course");
        }

        StudentPurchase purchase = new StudentPurchase();
        purchase.setStudent(student);
        purchase.setCourse(course);
        purchase.setRazorpayPaymentId(razorpayPaymentId);
        purchase.setAmountPaid(amountPaid);
        purchase.setIsActive(true);
        purchase.setPurchasedAt(LocalDateTime.now());

        if (validityDays != null) {
            purchase.setExpiryDate(LocalDateTime.now().plusDays(validityDays));
        }

        // Increment enrollment count on the course
        course.setEnrollmentCount(
                course.getEnrollmentCount() == null ? 1 : course.getEnrollmentCount() + 1
        );
        courseRepository.save(course);

        return purchaseRepository.save(purchase);
    }

    /**
     * Deactivates a purchase (called by admin on refund).
     * Student immediately loses course access and doubt-posting ability.
     */
    @Transactional
    public void deactivatePurchase(Long purchaseId) {
        StudentPurchase purchase = purchaseRepository.findById(purchaseId)
                .orElseThrow(() -> new RuntimeException("Purchase not found: " + purchaseId));
        purchase.setIsActive(false);
        purchaseRepository.save(purchase);
    }

    /**
     * Returns summary of what a student has purchased.
     * Used by the student's "My Courses" page.
     */
    public List<Map<String, Object>> getStudentPurchases(Long studentId) {
        return purchaseRepository.findAllActiveByStudentId(studentId)
                .stream()
                .map(sp -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("purchaseId",    sp.getId());
                    m.put("courseId",      sp.getCourse().getId());
                    m.put("courseTitle",   sp.getCourse().getTitle());
                    m.put("amountPaid",    sp.getAmountPaid());
                    m.put("purchasedAt",   sp.getPurchasedAt());
                    m.put("expiryDate",    sp.getExpiryDate());
                    m.put("isLifetime",    sp.getExpiryDate() == null);

                    // Resolve bundle-included courses for display
                    List<String> bundledCourses = bundleRepository
                            .findByBundleCourseId(sp.getCourse().getId())
                            .stream()
                            .map(cb -> cb.getIncludedCourse().getTitle())
                            .collect(Collectors.toList());
                    m.put("bundledCourses", bundledCourses);

                    return m;
                })
                .collect(Collectors.toList());
    }

    /** Quick check used in doubt controller as a fallback if needed */
    public boolean hasAccessToCourse(Long studentId, Long courseId) {
        return !purchaseRepository.findActiveAccessForCourse(studentId, courseId).isEmpty();
    }
}