package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoubtAttachmentDTO {

    private Long id;

    private Long doubtId;

    private String fileUrl;

    private String fileType;

    private Integer fileSizeKb;

    private Boolean uploadedByStudent;

    private LocalDateTime createdAt;
}