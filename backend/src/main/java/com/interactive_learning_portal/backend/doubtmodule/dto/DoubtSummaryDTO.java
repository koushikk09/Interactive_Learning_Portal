package com.interactive_learning_portal.backend.doubtmodule.dto;

import com.interactive_learning_portal.backend.doubtmodule.entity.DoubtStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DoubtSummaryDTO {
    private Long id;
    private String title;
    private String subjectName;
    private String courseTitle;
    private DoubtStatus status;
    private LocalDateTime createdAt;
    private boolean hasUnread;   // true if student has unread teacher responses
}