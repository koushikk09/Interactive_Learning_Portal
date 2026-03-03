package com.interactive_learning_portal.backend.doubtbot.dto;
import lombok.Data;

/**
 * Lightweight projection of the Student entity from the auth-module.
 * Populated by AuthModuleClient when resolving student details.
 */
@Data
public class StudentInfoDTO {
    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String profileImageUrl;
    private String gradeLevel;
}