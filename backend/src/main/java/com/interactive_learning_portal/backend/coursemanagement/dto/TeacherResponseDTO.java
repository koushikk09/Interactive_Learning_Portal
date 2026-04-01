package com.interactive_learning_portal.backend.coursemanagement.dto;

import lombok.Data;

@Data
public class TeacherResponseDTO {

    private Long id;
    private Long userId;
    private String email;
    private String qualification;
    private String fullName;
    private String subject;
    private Integer experienceYears;
    private String verificationStatus;
}