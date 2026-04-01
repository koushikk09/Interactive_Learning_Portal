package com.interactive_learning_portal.backend.feedback.dto;

import com.interactive_learning_portal.backend.feedback.enums.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

public class FeedbackResponse {

    @Data
    public static class FeedbackSubmitResponse {
        private Long id;
        private FeedbackType feedbackType;
        private FeedbackStatus status;
        private String referenceName;
        private LocalDateTime createdAt;
    }

    @Data
    public static class AdminFeedbackResponse {
        private Long id;
        private FeedbackType feedbackType;
        private FeedbackSource feedbackSource;
        private FeedbackStatus status;
        private FeedbackSeverity severity;
        private FeedbackCategory category;
        private Long studentId;
        private Long parentId;
        private Long referenceId;
        private String referenceName;
        private String title;
        private String description;
        private String suggestions;
        private Integer rating;
        private List<AttachmentDto> attachments;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    public static class FeedbackHistoryResponse {
        private Long id;
        private FeedbackType feedbackType;
        private FeedbackCategory category;
        private FeedbackStatus status;
        private String referenceName;
        private String title;
        private Integer rating;
        private LocalDateTime createdAt;
    }

    @Data
    public static class ReferenceNameDto {
        private Long referenceId;
        private String referenceName;

        public ReferenceNameDto(Long referenceId, String referenceName) {
            this.referenceId = referenceId;
            this.referenceName = referenceName;
        }
    }

    @Data
    public static class AttachmentDto {
        private Long id;
        private String fileUrl;
        private String fileName;
        private String fileType;
    }
}