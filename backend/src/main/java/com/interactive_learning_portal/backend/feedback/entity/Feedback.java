package com.interactive_learning_portal.backend.feedback.entity;

import com.interactive_learning_portal.backend.feedback.enums.*;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Single entity covering all 4 feedback types:
 *   COURSE       – rating + description, linked to a course
 *   TEST         – rating + description, linked to a test attempt
 *   PARENT       – title + category + description (+ attachments), linked to parent & student
 *   APPLICATION  – category + severity + description (+ attachments), any role
 *
 * Who can submit:
 *   COURSE / TEST       → STUDENT (or TEACHER)
 *   PARENT              → PARENT only
 *   APPLICATION         → any authenticated user
 *
 * All role-specific IDs (studentId, parentId, teacherId) are resolved server-side
 * from the JWT token — they are never accepted from the client request body.
 */
@Entity
@Table(name = "feedback")
@Data
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Who submitted ──────────────────────────────────────────────────────────

    /** users.id of the person who submitted — sourced from JWT sub claim */
    @Column(name = "submitted_by_user_id", nullable = false)
    private Long submittedByUserId;

    /** "STUDENT" | "TEACHER" | "PARENT" | "ADMIN" — sourced from JWT role claim */
    @Column(name = "submitter_role", nullable = false, length = 20)
    private String submitterRole;

    // ── Discriminator ──────────────────────────────────────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(name = "feedback_type", nullable = false, length = 30)
    private FeedbackType feedbackType;

    // ── Common fields ──────────────────────────────────────────────────────────

    @Column(name = "description", columnDefinition = "TEXT", nullable = false)
    private String description;

    /** 1–5 star rating; used by COURSE and TEST feedback */
    @Column(name = "rating")
    private Integer rating;

    // ── COURSE feedback ────────────────────────────────────────────────────────

    @Column(name = "course_id")
    private Long courseId;

    // ── TEST feedback ──────────────────────────────────────────────────────────

    @Column(name = "test_attempt_id")
    private Long testAttemptId;

    @Column(name = "test_id")
    private Long testId;

    // ── Profile IDs resolved from the JWT token ────────────────────────────────

    /** students.id — set when submitter role is STUDENT (or for PARENT feedback child ref) */
    @Column(name = "student_id")
    private Long studentId;

    /** parents.id — set when submitter role is PARENT */
    @Column(name = "parent_id")
    private Long parentId;

    /** teachers.id — set when submitter role is TEACHER */
    @Column(name = "teacher_id")
    private Long teacherId;

    // ── PARENT feedback ────────────────────────────────────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(name = "parent_category", length = 30)
    private ParentFeedbackCategory parentCategory;

    @Column(name = "title", length = 255)
    private String title;

    // ── APPLICATION feedback ───────────────────────────────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(name = "app_category", length = 30)
    private AppFeedbackCategory appCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", length = 20)
    private FeedbackSeverity severity;

    // ── Admin management ───────────────────────────────────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(name = "admin_status", nullable = false, length = 20)
    private FeedbackAdminStatus adminStatus = FeedbackAdminStatus.UNDER_REVIEW;

    @Column(name = "admin_notes", columnDefinition = "TEXT")
    private String adminNotes;

    @Column(name = "reviewed_by_admin_id")
    private Long reviewedByAdminId;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    // ── User notification ──────────────────────────────────────────────────────

    @Column(name = "is_read_by_user", nullable = false)
    private Boolean isReadByUser = false;

    // ── Timestamps ─────────────────────────────────────────────────────────────

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ── Attachments (PARENT + APPLICATION) ────────────────────────────────────

    @OneToMany(mappedBy = "feedback", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.LAZY)
    private List<FeedbackAttachment> attachments = new ArrayList<>();
}
