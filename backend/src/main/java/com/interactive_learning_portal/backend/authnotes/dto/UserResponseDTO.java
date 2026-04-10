package com.interactive_learning_portal.backend.authnotes.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class UserResponseDTO {

    private Long id;
    private String fullName;
    private String email;
    private String role;
    private String status;
    private LocalDateTime joined;
    private int courses;
    private String lastActive;
}