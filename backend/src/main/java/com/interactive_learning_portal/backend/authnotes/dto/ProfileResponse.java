package com.interactive_learning_portal.backend.authnotes.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProfileResponse {
    private String role;
    private Long id;
    private String fullName;
    private String email;
    private String profileImageUrl;
    //STUDENT
    private String parentName;
    private String parentEmail;
    private LocalDate dateOfBirth;
    private String gradeLevel;
    //TEACHER
    private String qualification;
    private List<String> subjects;
    private Integer experienceYears;
    private String bio;

    private Long studentId;
    private Long parentId;
    private Long teacherId;
    private Long adminId;




}
