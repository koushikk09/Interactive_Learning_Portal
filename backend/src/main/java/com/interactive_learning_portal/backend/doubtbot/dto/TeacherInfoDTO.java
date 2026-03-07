package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Data;

/**
 * Lightweight projection of the Teacher entity from the auth-module.
 * Populated by AuthModuleClient when resolving teacher details.
 */
@Data
public class TeacherInfoDTO {
    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String profileImageUrl;
    private String qualification;
    private String specialization;
}
