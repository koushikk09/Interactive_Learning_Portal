package com.interactive_learning_portal.backend.feedback.dto;

import com.interactive_learning_portal.backend.feedback.enums.FeedbackCategory;
import com.interactive_learning_portal.backend.feedback.enums.FeedbackSeverity;
import jakarta.validation.constraints.*;

// ─────────────────────────────────────────────────────────────────────────────
// 1. TEST FEEDBACK  (triggered after test submit)
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Student submits this right after completing a test.
 * testId is passed as a @PathVariable, not in body — keeps the form minimal.
 */
public class FeedbackRequest {

    public static class TestFeedbackRequest {

        @NotNull(message = "Rating is required for test feedback")
        @Min(value = 1, message = "Rating must be between 1 and 5")
        @Max(value = 5, message = "Rating must be between 1 and 5")
        private Integer rating;

        @Size(max = 2000, message = "Review must not exceed 2000 characters")
        private String description;

        public Integer getRating() { return rating; }
        public void setRating(Integer rating) { this.rating = rating; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 2. COURSE FEEDBACK  (from My Courses → course overview)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * courseId is passed as a @PathVariable.
     */
    public static class CourseFeedbackRequest {

        @NotNull(message = "Rating is required for course feedback")
        @Min(value = 1, message = "Rating must be between 1 and 5")
        @Max(value = 5, message = "Rating must be between 1 and 5")
        private Integer rating;

        @Size(max = 2000, message = "Review must not exceed 2000 characters")
        private String description;

        public Integer getRating() { return rating; }
        public void setRating(Integer rating) { this.rating = rating; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 3. APPLICATION FEEDBACK  (student → sidebar → Feedback)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Attachments are handled as a separate multipart upload call that returns
     * file URLs; those URLs are passed here in the attachmentUrls list.
     * Alternatively wire up a multipart form-data endpoint in the controller.
     */
    public static class ApplicationFeedbackRequest {

        @NotNull(message = "Category is required")
        private FeedbackCategory category; // PAYMENT | COURSE_ISSUES | APPLICATION_FEEDBACK | OTHERS

        @Size(max = 255, message = "Title must not exceed 255 characters")
        private String title;

        @NotBlank(message = "Description is required")
        @Size(max = 3000, message = "Description must not exceed 3000 characters")
        private String description;

        private FeedbackSeverity severity = FeedbackSeverity.LOW;

        public FeedbackCategory getCategory() { return category; }
        public void setCategory(FeedbackCategory category) { this.category = category; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public FeedbackSeverity getSeverity() { return severity; }
        public void setSeverity(FeedbackSeverity severity) { this.severity = severity; }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 4. PARENT FEEDBACK  (parent → sidebar → Feedback)
    // ─────────────────────────────────────────────────────────────────────────

    // ─────────────────────────────────────────────────────────────────────────
// 4. PARENT FEEDBACK (UPDATED)
// ─────────────────────────────────────────────────────────────────────────

    public static class ParentFeedbackRequest {

        @NotNull(message = "Category is required")
        private FeedbackCategory category;

        @NotNull(message = "Student ID is required")
        private Long studentId;

        // For APPLICATION & OTHER
        @Size(max = 255, message = "Title must not exceed 255 characters")
        private String title;

        // Common
        @Size(max = 3000, message = "Description must not exceed 3000 characters")
        private String description;

        // For STUDENT_PERFORMANCE & COURSE
        @Min(value = 1, message = "Rating must be between 1 and 5")
        @Max(value = 5, message = "Rating must be between 1 and 5")
        private Integer rating;

        // Only for APPLICATION
        private FeedbackSeverity severity;

        public FeedbackCategory getCategory() { return category; }
        public void setCategory(FeedbackCategory category) { this.category = category; }

        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public Integer getRating() { return rating; }
        public void setRating(Integer rating) { this.rating = rating; }

        public FeedbackSeverity getSeverity() { return severity; }
        public void setSeverity(FeedbackSeverity severity) { this.severity = severity; }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 5. ADMIN STATUS UPDATE
    // ─────────────────────────────────────────────────────────────────────────

    public static class UpdateStatusRequest {

        @NotNull(message = "Status is required")
        private com.interactive_learning_portal.backend.feedback.enums.FeedbackStatus status;

        public com.interactive_learning_portal.backend.feedback.enums.FeedbackStatus getStatus() { return status; }
        public void setStatus(com.interactive_learning_portal.backend.feedback.enums.FeedbackStatus status) { this.status = status; }
    }
}