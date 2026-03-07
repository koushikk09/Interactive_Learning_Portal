package com.interactive_learning_portal.backend.coursemanagement.dto;

public class ExamResponseDTO {

    private Long id;
    private String name;

    public ExamResponseDTO(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}