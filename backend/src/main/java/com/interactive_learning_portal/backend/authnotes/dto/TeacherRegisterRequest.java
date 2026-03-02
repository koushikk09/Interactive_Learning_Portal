package com.interactive_learning_portal.backend.authnotes.dto;

import lombok.Data;

@Data
public class TeacherRegisterRequest {
    private String fullName;
    private String email;
    private String password;

    private String qualification;
    private String specialization;
    private Integer experienceYears;
    private String bio;
}
