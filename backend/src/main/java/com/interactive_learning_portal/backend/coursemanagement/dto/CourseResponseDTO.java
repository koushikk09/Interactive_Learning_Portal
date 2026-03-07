package com.interactive_learning_portal.backend.coursemanagement.dto;

public class CourseResponseDTO {

    private Long id;
    private String title;

    public CourseResponseDTO(Long id, String title) {
        this.id = id;
        this.title = title;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }
}