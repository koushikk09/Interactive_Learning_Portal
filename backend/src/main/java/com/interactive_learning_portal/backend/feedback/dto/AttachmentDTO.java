package com.interactive_learning_portal.backend.feedback.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AttachmentDTO {
    private Long id;
    private String fileName;
    private String fileUrl;
    private String fileType;
    private Long fileSizeKb;
    private LocalDateTime uploadedAt;
}