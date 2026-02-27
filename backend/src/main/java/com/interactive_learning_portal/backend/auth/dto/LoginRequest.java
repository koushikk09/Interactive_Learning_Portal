package com.interactive_learning_portal.backend.auth.dto;

import lombok.Data;
@Data
public class LoginRequest {
    private String email;
    private String password;
}
