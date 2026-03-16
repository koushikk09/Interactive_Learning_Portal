package com.interactive_learning_portal.backend.feedback.dto;

import com.interactive_learning_portal.backend.feedback.enums.*;
import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * Request DTO for submitting feedback.
 *
 * IMPORTANT — IDs that the frontend must NOT send:
 *   The caller's own userId / studentId / teacherId / parentId are resolved
 *   server-side from the JWT token. Do not include them here.
 *
 * The only ID that comes from the client is:
 *   studentId  — only for PARENT feedback, to identify which child the
 *                parent is submitting feedback about.
 */
@Data
public class FeedbackRequest {

    @NotNull(message = "Feedback type is required")
    private FeedbackType feedbackType;

    @NotBlank(message = "Description is required")
    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    // ── COURSE + TEST ──────────────────────────────────────────────────────────

    @Min(value = 1, message = "Rating must be between 1 and 5")
    @Max(value = 5, message = "Rating must be between 1 and 5")
    private Integer rating;

    // ── COURSE ─────────────────────────────────────────────────────────────────

    private Long courseId;

    // ── TEST ───────────────────────────────────────────────────────────────────

    private Long testAttemptId;
    private Long testId;

    // ── PARENT ─────────────────────────────────────────────────────────────────
    // studentId here = the child's studentId the parent selects in the UI.
    // It is NOT the submitter's own profile id — that is resolved from the token.

    private Long studentId;
    private ParentFeedbackCategory parentCategory;

    @Size(max = 255, message = "Title cannot exceed 255 characters")
    private String title;

    // ── APPLICATION ────────────────────────────────────────────────────────────

    private AppFeedbackCategory appCategory;
    private FeedbackSeverity severity;
}
