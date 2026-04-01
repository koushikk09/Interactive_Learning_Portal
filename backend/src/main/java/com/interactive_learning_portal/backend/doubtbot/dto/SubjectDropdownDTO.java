package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SubjectDropdownDTO {
    private Long subjectId;  // Changed from subjectId to subjectId
    private String subjectName;
    private List<Long> subjectIds;
    private Long unreadCount;
}