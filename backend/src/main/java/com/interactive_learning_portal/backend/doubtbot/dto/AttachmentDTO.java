/**
 * AttachmentDTO is a unified Data Transfer Object used to represent file attachments
 * associated with doubts and doubt responses.
 *
 * This DTO replaces separate models for doubt attachments and response attachments,
 * simplifying the design by using a single structure.
 *
 * USAGE LOGIC:
 *    - If responseId is NULL  → the attachment belongs to a doubt (question).
 *    - If responseId is NOT NULL → the attachment belongs to a doubt response (answer).
 *
 * FIELDS:
 *    - id          : Unique identifier of the attachment.
 *    - doubtId     : ID of the associated doubt.
 *    - responseId  : ID of the associated response (nullable).
 *    - fileName    : Original name of the uploaded file.
 *    - fileUrl     : Accessible URL to retrieve/view the file.
 *    - fileType    : MIME type of the file (e.g., image/png, application/pdf).
 *    - fileSizeKb  : File size in kilobytes.
 *    - createdAt   : Timestamp when the file was uploaded.
 *
 * CORE FEATURES:
 *    - Supports both question and response attachments using a single DTO.
 *    - Enables easy rendering of attachments in UI (images, PDFs, etc.).
 *    - Designed for efficient data transfer between backend and frontend.
 *
 * DESIGN NOTES:
 *    - Uses Builder pattern for flexible and readable object creation.
 *    - Keeps attachment handling consistent across the application.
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