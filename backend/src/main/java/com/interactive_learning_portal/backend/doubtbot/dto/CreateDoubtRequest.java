package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Data;

@Data
public class CreateDoubtRequest {

    private Long studentId;    // student.id (from LoginResponse.profileId)
    private Long subjectId;
    private Long chapterId;    // optional
    private Long topicId;      // optional
    private String title;
    private String questionText;
}