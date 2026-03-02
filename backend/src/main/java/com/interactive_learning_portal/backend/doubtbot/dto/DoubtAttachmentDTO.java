package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class DoubtAttachmentDTO {

    private Long id;
    private Long doubtId;
    private String fileUrl;
    private String fileType;
    private Integer fileSizeKb;
    private Boolean uploadedByStudent;
    private LocalDateTime createdAt;
}