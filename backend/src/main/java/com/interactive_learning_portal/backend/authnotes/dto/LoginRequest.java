package com.interactive_learning_portal.backend.authnotes.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String password;
}
