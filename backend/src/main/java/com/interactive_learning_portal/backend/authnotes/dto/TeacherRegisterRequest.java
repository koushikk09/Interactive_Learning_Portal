package com.interactive_learning_portal.backend.authnotes.dto;

import lombok.Data;

import java.util.List;

@Data
public class TeacherRegisterRequest {
    private String fullName;
    private String email;
    private String password;

    private String qualification;
    private List<Long> subjectIds;
    private Integer experienceYears;
    private String bio;
}
