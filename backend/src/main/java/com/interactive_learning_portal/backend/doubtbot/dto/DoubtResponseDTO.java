package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class DoubtResponseDTO {

    private Long id;
    private Long doubtId;

    // Teacher info (resolved via auth-module client)
    private Long teacherId;
    private String teacherName;
    private String teacherProfileImage;

    private String responseText;
    private Long relatedVideoId;
    private Long relatedTopicId;

    private Boolean isHelpful;
    private Boolean isRead;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}