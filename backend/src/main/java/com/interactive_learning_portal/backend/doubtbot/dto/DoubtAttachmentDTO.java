package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class DoubtAttachmentDTO {
    private Long id;
    private String fileUrl;
    private String fileName;
    private String fileType;
    private Long fileSizeKb;
    private LocalDateTime createdAt;
}