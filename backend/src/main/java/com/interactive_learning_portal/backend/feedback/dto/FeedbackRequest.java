package com.interactive_learning_portal.backend.feedback.dto;

import com.interactive_learning_portal.backend.feedback.enums.FeedbackCategory;
import com.interactive_learning_portal.backend.feedback.enums.FeedbackSeverity;
import com.interactive_learning_portal.backend.feedback.enums.*;
import jakarta.validation.constraints.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public class FeedbackRequest {

    // Student Test Feedback
    public static class TestFeedbackRequest {
        @NotNull(message = "Rating is required")
        @Min(1) @Max(5)
        private Integer rating;
        @Size(max = 2000)
        private String description;

        public Integer getRating() { return rating; }
        public void setRating(Integer rating) { this.rating = rating; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    // Student Course Feedback
    public static class CourseFeedbackRequest {
        @NotNull(message = "Rating is required")
        @Min(1) @Max(5)
        private Integer rating;
        @Size(max = 2000)
        private String description;

        public Integer getRating() { return rating; }
        public void setRating(Integer rating) { this.rating = rating; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    // Student Application Feedback (with category)
    public static class StudentAppFeedbackRequest {
        @NotBlank(message = "Title is required")
        @Size(max = 255)
        private String title;
        @NotBlank(message = "Description is required")
        @Size(max = 3000)
        private String description;
        private FeedbackCategory category;
        private FeedbackSeverity severity = FeedbackSeverity.LOW;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public FeedbackCategory getCategory() { return category; }
        public void setCategory(FeedbackCategory category) { this.category = category; }
        public FeedbackSeverity getSeverity() { return severity; }
        public void setSeverity(FeedbackSeverity severity) { this.severity = severity; }
    }

    // Parent Generic Feedback
    public static class ParentAppFeedbackRequest {
        @NotBlank(message = "Title is required")
        @Size(max = 255)
        private String title;
        @NotBlank(message = "Description is required")
        @Size(max = 3000)
        private String description;
        @Size(max = 1000)
        private String suggestions;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getSuggestions() { return suggestions; }
        public void setSuggestions(String suggestions) { this.suggestions = suggestions; }
    }

    // Admin Status Update
    public static class UpdateStatusRequest {
        @NotNull(message = "Status is required")
        private FeedbackStatus status;

        public FeedbackStatus getStatus() { return status; }
        public void setStatus(FeedbackStatus status) { this.status = status; }
    }
}