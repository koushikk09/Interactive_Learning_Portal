package com.interactive_learning_portal.backend.coursemanagement.dto;

import lombok.Data;

import java.util.List;

@Data
public class TeacherResponseDTO {

    private Long id;
    private Long userId;
    private String email;
    private String qualification;
    private String fullName;

    private List<String> subjects;
    private Integer experienceYears;
    private String verificationStatus;
}