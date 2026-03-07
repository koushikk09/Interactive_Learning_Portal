package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Data;

/**
 * Lightweight projection of the Subject entity from the course-management module.
 */
@Data
public class SubjectInfoDTO {
    private Long id;
    private String name;
    private String description;
    private Long courseId;
    private String courseName;
}
