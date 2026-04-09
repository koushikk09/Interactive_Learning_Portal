package com.interactive_learning_portal.backend.authnotes.dto;

import lombok.Data;

@Data
public class TeacherResponseDTO {

    private Long teacherId;
    private Long userId;
    private String name;
    private String email;
    private String qualification;
    private Integer experienceYears;
}