package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class AttachmentDTO {
    private Long id;
    private Long doubtId;
    private Long responseId;
    private String fileName;
    private String fileType;
    private Long fileSizeKb;
    private String base64Data; // Base64 encoded file data for rendering
    private LocalDateTime createdAt;
}