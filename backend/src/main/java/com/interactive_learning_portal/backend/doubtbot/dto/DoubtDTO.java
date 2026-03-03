package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class DoubtDTO {

    private Long id;

    // Student info (resolved via auth-module client)
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private String studentProfileImageUrl;

    // Course / subject hierarchy (IDs only – names resolved from course module)
    private Long courseId;
    private String courseTitle;
    private Long subjectId;
    private String subjectName;
    private Long chapterId;
    private Long topicId;

    // Content
    private String title;
    private String questionText;

    // Status
    private String status;
    private Boolean resolved;
    private LocalDateTime resolvedAt;

    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Nested collections
    private List<DoubtAttachmentDTO> attachments;
    private List<DoubtResponseDTO> responses;

    // Counts
    private Long unreadResponseCount;
    private Long totalResponseCount;
}