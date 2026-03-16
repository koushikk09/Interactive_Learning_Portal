package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Data;

@Data
public class CreateDoubtRequest {

    // NOTE: studentId is NO LONGER sent by the frontend.
    // It is resolved by the controller from the JWT token and injected here
    // before the request is passed to the service.
    private Long studentId;

    private Long subjectId;
    private Long chapterId;    // optional
    private Long topicId;      // optional
    private String title;
    private String questionText;
}