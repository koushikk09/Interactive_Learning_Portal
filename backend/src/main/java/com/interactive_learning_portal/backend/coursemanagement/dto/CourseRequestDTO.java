package com.interactive_learning_portal.backend.coursemanagement.dto;

public class CourseRequestDTO {

    private String title;
    private Long examId;
    private Long subjectId;
    private Long courseTypeId;

    public String getTitle() {
        return title;
    }

    public Long getExamId() {
        return examId;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public Long getCourseTypeId() {
        return courseTypeId;
    }
}