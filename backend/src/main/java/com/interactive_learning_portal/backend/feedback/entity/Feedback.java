package com.interactive_learning_portal.backend.feedback.entity;

import com.interactive_learning_portal.backend.feedback.enums.*;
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
                @Index(name = "idx_feedback_type", columnList = "feedback_type"),
                @Index(name = "idx_feedback_status", columnList = "status"),
                @Index(name = "idx_feedback_student", columnList = "student_id"),
                @Index(name = "idx_feedback_parent", columnList = "parent_id"),
                @Index(name = "idx_feedback_reference", columnList = "reference_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 30)
    private FeedbackCategory category;

    // Only one of these will be non-null based on source
    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "parent_id")
    private Long parentId;

    @Column(name = "reference_id")
    private Long referenceId;

    @Column(name = "reference_name", length = 255)
    private String referenceName;

    @Column(name = "title", length = 255)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "suggestions", columnDefinition = "TEXT")
    private String suggestions;

    @Column(name = "rating")
    private Integer rating;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "feedback", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FeedbackAttachment> attachments = new ArrayList<>();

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