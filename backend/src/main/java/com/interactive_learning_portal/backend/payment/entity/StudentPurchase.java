package com.interactive_learning_portal.backend.payment.entity;

import com.interactive_learning_portal.backend.authnotes.entity.Student;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Records every course a student has purchased.
 * Used by the doubt module to gate access:
 *   - student can only post doubts on subjects from courses they own
 * Bundle logic: if a student bought a bundle course, all includedCourses
 *   in course_bundles are also accessible (checked in StudentPurchaseRepository).
 */
@Entity
@Table(name = "student_purchases")
@Data
public class StudentPurchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    /** Razorpay payment ID for traceability */
    private String razorpayPaymentId;

    /** Amount paid in INR (stored as full units, not paise) */
    private Double amountPaid;

    /** NULL = lifetime access.  Non-null = expires at this timestamp. */
    private LocalDateTime expiryDate;

    /** Set to false when admin issues a refund */
    private Boolean isActive = true;

    private LocalDateTime purchasedAt = LocalDateTime.now();
}