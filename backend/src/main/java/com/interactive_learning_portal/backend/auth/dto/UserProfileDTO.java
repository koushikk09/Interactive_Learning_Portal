package com.interactive_learning_portal.backend.auth.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserProfileDTO {

    private Long userId;
    private String fullName;
    private String email;
    private String role;
    private String profileImageUrl;
}
