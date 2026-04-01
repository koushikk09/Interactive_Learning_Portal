package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Data;

@Data
public class CreateDoubtRequest {
    private Long studentId;
    private Long courseId;  // Added courseId field
    private Long subjectId;
    private Long chapterId;
    private Long topicId;
    private String title;
    private String questionText;
}