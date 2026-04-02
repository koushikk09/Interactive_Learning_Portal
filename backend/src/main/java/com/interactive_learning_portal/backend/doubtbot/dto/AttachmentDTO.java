// ─── FILE: dto/AttachmentDTO.java ─────────────────────────────────────────────
package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * imageData = Base64-encoded string of the file bytes.
 * Frontend renders: <img src="data:{mimeType};base64,{imageData}" />
 * For non-image files the frontend can offer a download link using the same URI.
 */
@Data
@Builder
public class AttachmentDTO {
    private Long   id;
    private Long   doubtId;
    private Long   responseId;    // null = question attachment
    private String fileName;
    private String mimeType;
    /** Base64-encoded file bytes — ready for data URI */
    private String imageData;
    private Long   fileSizeKb;
    private LocalDateTime createdAt;
}