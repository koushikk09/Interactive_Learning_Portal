package com.interactive_learning_portal.backend.feedback.dto;

import com.interactive_learning_portal.backend.feedback.enums.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Unified response DTO for all feedback types.
 * Null fields are simply omitted in JSON if you add
 * @JsonInclude(JsonInclude.Include.NON_NULL) to this class.
 */
@Data
public class FeedbackResponse {

    private Long id;
    private FeedbackType feedbackType;
    private String submitterRole;
    private Long submittedByUserId;
    private String submittedByName;   // optionally resolved by service

    // Common
    private String description;
    private Integer rating;

    // COURSE
    private Long courseId;

    // TEST
    private Long testAttemptId;
    private Long testId;

    // Role-mapped profile IDs (resolved from JWT, stored server-side)
    private Long studentId;   // set for STUDENT submitters (or PARENT feedback child ref)
    private Long parentId;    // set for PARENT submitters
    private Long teacherId;   // set for TEACHER submitters

    // PARENT feedback specific
    private ParentFeedbackCategory parentCategory;
    private String title;

    // APPLICATION feedback specific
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
