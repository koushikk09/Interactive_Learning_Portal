package com.interactive_learning_portal.backend.feedback.dto;

import com.interactive_learning_portal.backend.feedback.enums.*;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class FeedbackRequest {

    @NotNull(message = "Feedback type is required")
    private FeedbackType feedbackType;

    @NotBlank(message = "Description is required")
    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    // ── COURSE + TEST ──────────────────────────────────────
    @Min(value = 1, message = "Rating must be between 1 and 5")
    @Max(value = 5, message = "Rating must be between 1 and 5")
    private Integer rating;

    // ── COURSE ─────────────────────────────────────────────
    private Long courseId;

    // ── TEST ───────────────────────────────────────────────
    private Long testAttemptId;
    private Long testId;

    // ── PARENT ─────────────────────────────────────────────
    private Long studentId;
    private ParentFeedbackCategory parentCategory;

    @Size(max = 255, message = "Title cannot exceed 255 characters")
    private String title;

    // ── APPLICATION ────────────────────────────────────────
    private AppFeedbackCategory appCategory;
    private FeedbackSeverity severity;
}