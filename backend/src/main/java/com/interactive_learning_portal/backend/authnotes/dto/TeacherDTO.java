package com.interactive_learning_portal.backend.authnotes.dto;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class TeacherDTO {

    private Long id;
    private Long userId;

    private String fullName;
    private String email;

    private String qualification;
    private List<String> subjects;
    private Integer experienceYears;

    private String profileImageUrl;
}