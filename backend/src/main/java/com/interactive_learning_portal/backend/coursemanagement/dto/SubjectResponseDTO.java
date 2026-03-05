package com.interactive_learning_portal.backend.coursemanagement.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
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