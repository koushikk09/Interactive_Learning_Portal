package com.interactive_learning_portal.backend.authnotes.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class StudentRegisterRequest {
    public String fullName;
    public String email;
    public String password;

    public String parentName;
    public String parentEmail;

    public LocalDate dateOfBirth;
    public String gradeLevel;
}
