package com.interactive_learning_portal.backend.feedback.dto;

import com.interactive_learning_portal.backend.feedback.enums.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Unified response DTO for all feedback types.
 * Null fields are simply omitted in JSON (use @JsonInclude(NON_NULL) on the controller/class if desired).
 */
@Data
public class FeedbackResponse {

    private Long id;
    private FeedbackType feedbackType;
    private String submitterRole;
    private Long submittedByUserId;
    private String submittedByName;    // resolved by service layer

    // Common
    private String description;
    private Integer rating;

    // COURSE
    private Long courseId;

    // TEST
    private Long testAttemptId;
    private Long testId;

    // PARENT
    private Long parentId;
    private Long studentId;
    private ParentFeedbackCategory parentCategory;
    private String title;

    // APPLICATION
    private AppFeedbackCategory appCategory;
    private FeedbackSeverity severity;

    // Admin
    private FeedbackAdminStatus adminStatus;
    private String adminNotes;
    private Long reviewedByAdminId;
    private LocalDateTime reviewedAt;

    // Notification
    private Boolean isReadByUser;

    // Attachments
    private List<AttachmentDTO> attachments;

    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}