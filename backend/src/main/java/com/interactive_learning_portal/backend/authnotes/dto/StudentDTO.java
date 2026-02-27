package com.interactive_learning_portal.backend.authnotes.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StudentDTO {

    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String gradeLevel;
    private String profileImageUrl;
}