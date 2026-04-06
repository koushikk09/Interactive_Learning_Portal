/** Author name: Emireddy Roshini
 * AttachmentDTO is a unified Data Transfer Object used to represent file attachments
 * associated with doubts and doubt responses.
 *
 * This DTO replaces separate models for doubt attachments and response attachments,
 * simplifying the design by using a single structure.
 *
 * USAGE LOGIC:
 *    - If responseId is NULL  → the attachment belongs to a doubt (question).
 *    - If responseId is NOT NULL → the attachment belongs to a doubt response (answer).
 */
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