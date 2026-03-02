package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class StudentDoubtListDTO {

    private Long studentId;
    private String studentName;
    private String studentEmail;
    private String profileImageUrl;
    private LocalDateTime lastDoubtTimestamp;
    private Long totalDoubts;
    private Long openDoubts;
}