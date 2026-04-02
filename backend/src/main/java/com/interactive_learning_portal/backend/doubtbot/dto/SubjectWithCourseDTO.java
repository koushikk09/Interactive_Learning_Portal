package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubjectWithCourseDTO {
    private Long subjectId;
    private String subjectName;
    private Long courseId;
    private String courseTitle;
    private Long unreadCount;
}