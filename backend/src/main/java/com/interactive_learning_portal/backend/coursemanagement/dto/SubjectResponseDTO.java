package com.interactive_learning_portal.backend.coursemanagement.dto;

import java.time.LocalDateTime;

public class SubjectResponseDTO {

    private Long id;
    private String name;
    private String description;
    private String iconUrl;
    private Integer displayOrder;
    private Boolean isActive;

    private Long courseId;
    private String courseName;

    private LocalDateTime createdAt;

    // Getters and Setters
}