package com.interactive_learning_portal.backend.doubtmodule.dto;

import lombok.Data;

@Data
public class DoubtRequestDTO {
    private Long studentId;    // students.id (NOT users.id)
    private Long subjectId;
    private Long courseId;     // used for purchase verification
    private Long chapterId;    // optional
    private Long topicId;      // optional
    private String title;
    private String questionText;
}