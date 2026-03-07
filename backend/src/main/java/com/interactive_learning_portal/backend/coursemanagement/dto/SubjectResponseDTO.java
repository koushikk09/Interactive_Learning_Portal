package com.interactive_learning_portal.backend.coursemanagement.dto;

public class SubjectResponseDTO {

    private Long id;
    private String name;
    private String description;
    private int courseCount;

    public SubjectResponseDTO(Long id, String name, String description, int courseCount) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.courseCount = courseCount;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getCourseCount() {
        return courseCount;
    }
}