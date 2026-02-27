package com.interactive_learning_portal.backend.auth.dto;

import lombok.Data;

@Data
public class AdminRegisterRequest {
    private String fullName;
    private String email;
    private String password;
}
