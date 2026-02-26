package com.interactive_learning_portal.backend.authnotes.dto;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ParentDTO {

    private Long id;
    private Long userId;

    private String fullName;
    private String email;

    private String profileImageUrl;
}