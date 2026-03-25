// author name : Emireddy roshini
// This entity represents the Feedback table in the database
// It stores all feedback details like type, user info, description, rating, and status
// It also maintains a relationship with attachments and automatically tracks timestamps
package com.interactive_learning_portal.backend.feedback.entity;

import com.interactive_learning_portal.backend.feedback.enums.FeedbackCategory;
import com.interactive_learning_portal.backend.feedback.enums.FeedbackSeverity;
import com.interactive_learning_portal.backend.feedback.enums.FeedbackSource;
import com.interactive_learning_portal.backend.feedback.enums.FeedbackStatus;
import com.interactive_learning_portal.backend.feedback.enums.FeedbackType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "feedback",
        indexes = {
                @Index(name = "idx_feedback_type",      columnList = "feedback_type"),
                @Index(name = "idx_feedback_source",    columnList = "feedback_source"),
                @Index(name = "idx_feedback_status",    columnList = "status"),
                @Index(name = "idx_feedback_severity",  columnList = "severity"),
                @Index(name = "idx_feedback_student",   columnList = "student_id"),
                @Index(name = "idx_feedback_reference", columnList = "reference_id"),
                @Index(name = "idx_feedback_created",   columnList = "created_at")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── type / source / status / severity ────────────────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(name = "feedback_type", nullable = false, length = 20)
    private FeedbackType feedbackType;

    @Enumerated(EnumType.STRING)
    @Column(name = "feedback_source", nullable = false, length = 10)
    private FeedbackSource feedbackSource;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 15)
    private FeedbackStatus status = FeedbackStatus.OPEN;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", length = 10)
    private FeedbackSeverity severity = FeedbackSeverity.LOW;

    /**
     * Sub-category dropdown value.
     * APPLICATION → PAYMENT | COURSE_ISSUES | APPLICATION_FEEDBACK | OTHERS
     * PARENT      → ATTENDANCE | PERFORMANCE | RESULTS | OTHERS
     * TEST/COURSE → null
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 30)
    private FeedbackCategory category;

    // ── actor ids (resolved from JWT at controller level) ────────────────────

    /** users.id from JWT sub — always present */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** students.id — set for STUDENT feedback and PARENT feedback (linked child) */
    @Column(name = "student_id")
    private Long studentId;

    /** parents.id — set only for PARENT feedback */
    @Column(name = "parent_id")
    private Long parentId;

    // ── polymorphic reference (test or course) ───────────────────────────────

    /** tests.id OR courses.id depending on feedbackType */
    @Column(name = "reference_id")
    private Long referenceId;

    /** Stored at submit time so admin can read without a join */
    @Column(name = "reference_name", length = 255)
    private String referenceName;

    // ── content ──────────────────────────────────────────────────────────────

    @Column(name = "title", length = 255)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /** 1–5; null for APPLICATION and PARENT feedback */
    @Column(name = "rating")
    private Integer rating;

    // ── timestamps ───────────────────────────────────────────────────────────

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ── attachments (cascade) ─────────────────────────────────────────────────

    @OneToMany(mappedBy = "feedback", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FeedbackAttachment> attachments = new ArrayList<>();

    // ── lifecycle ─────────────────────────────────────────────────────────────

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}