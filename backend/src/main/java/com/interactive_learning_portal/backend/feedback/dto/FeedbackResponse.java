package com.interactive_learning_portal.backend.feedback.dto;

import com.interactive_learning_portal.backend.feedback.enums.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTOs for the feedback module.
 * One slim record for the submitter, one richer record for the admin panel.
 */
public class FeedbackResponse {

    // ─────────────────────────────────────────────────────────────────────────
    // Attachment summary (shared by both views)
    // ─────────────────────────────────────────────────────────────────────────

    public static class AttachmentDto {
        private Long id;
        private String fileUrl;
        private String fileName;
        private String fileType;

        public AttachmentDto() {}

        public AttachmentDto(Long id, String fileUrl, String fileName, String fileType) {
            this.id = id;
            this.fileUrl = fileUrl;
            this.fileName = fileName;
            this.fileType = fileType;
        }

        public Long getId() { return id; }
        public String getFileUrl() { return fileUrl; }
        public String getFileName() { return fileName; }
        public String getFileType() { return fileType; }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Submitter view  — returned after a successful POST
    // ─────────────────────────────────────────────────────────────────────────

    public static class FeedbackSubmitResponse {
        private Long id;
        private FeedbackType feedbackType;
        private FeedbackStatus status;
        private String referenceName;   // course/test title, null for APPLICATION/PARENT
        private LocalDateTime createdAt;

        public FeedbackSubmitResponse() {}

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public FeedbackType getFeedbackType() { return feedbackType; }
        public void setFeedbackType(FeedbackType feedbackType) { this.feedbackType = feedbackType; }

        public FeedbackStatus getStatus() { return status; }
        public void setStatus(FeedbackStatus status) { this.status = status; }

        public String getReferenceName() { return referenceName; }
        public void setReferenceName(String referenceName) { this.referenceName = referenceName; }

        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Admin view  — full details for the admin panel list & detail screen
    // ─────────────────────────────────────────────────────────────────────────

    public static class AdminFeedbackResponse {
        private Long id;
        private FeedbackType feedbackType;
        private FeedbackSource feedbackSource;
        private FeedbackStatus status;
        private FeedbackSeverity severity;
        private FeedbackCategory category;

        // Who submitted
        private Long userId;
        private Long studentId;
        private Long parentId;

        // What it's about
        private Long referenceId;
        private String referenceName;

        // Content
        private String title;
        private String description;
        private Integer rating;

        private List<AttachmentDto> attachments;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public AdminFeedbackResponse() {}

        // ── getters / setters ─────────────────────────────────────────────────

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public FeedbackType getFeedbackType() { return feedbackType; }
        public void setFeedbackType(FeedbackType feedbackType) { this.feedbackType = feedbackType; }

        public FeedbackSource getFeedbackSource() { return feedbackSource; }
        public void setFeedbackSource(FeedbackSource feedbackSource) { this.feedbackSource = feedbackSource; }

        public FeedbackStatus getStatus() { return status; }
        public void setStatus(FeedbackStatus status) { this.status = status; }

        public FeedbackSeverity getSeverity() { return severity; }
        public void setSeverity(FeedbackSeverity severity) { this.severity = severity; }

        public FeedbackCategory getCategory() { return category; }
        public void setCategory(FeedbackCategory category) { this.category = category; }

        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }

        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }

        public Long getParentId() { return parentId; }
        public void setParentId(Long parentId) { this.parentId = parentId; }

        public Long getReferenceId() { return referenceId; }
        public void setReferenceId(Long referenceId) { this.referenceId = referenceId; }

        public String getReferenceName() { return referenceName; }
        public void setReferenceName(String referenceName) { this.referenceName = referenceName; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public Integer getRating() { return rating; }
        public void setRating(Integer rating) { this.rating = rating; }

        public List<AttachmentDto> getAttachments() { return attachments; }
        public void setAttachments(List<AttachmentDto> attachments) { this.attachments = attachments; }

        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

        public LocalDateTime getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    }
}