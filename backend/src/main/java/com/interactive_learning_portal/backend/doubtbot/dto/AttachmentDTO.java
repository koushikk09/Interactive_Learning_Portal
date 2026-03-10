package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Single DTO for all attachments — replaces both DoubtAttachmentDTO and DoubtResponseAttachmentDTO.
 * responseId = null  → question attachment
 * responseId != null → response attachment
 */
@Data
@Builder
public class AttachmentDTO {
    private Long id;
    private Long doubtId;
    private Long responseId;       // null = question attachment, non-null = response attachment
    private String fileName;
    private String fileUrl;
    private String fileType;
    private Long fileSizeKb;
    private LocalDateTime createdAt;
}