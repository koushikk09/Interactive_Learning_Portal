package com.interactive_learning_portal.backend.doubtmodule.dto;

import lombok.Data;

@Data
public class StudentSubjectDTO {
    private Long subjectId;
    private String subjectName;
    private Long examId;
    private String examName;
    private Long courseId;
    private String courseTitle;
}