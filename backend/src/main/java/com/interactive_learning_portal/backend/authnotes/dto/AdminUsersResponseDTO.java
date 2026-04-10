package com.interactive_learning_portal.backend.authnotes.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor // ✅ THIS IS THE FIX
public class AdminUsersResponseDTO {

    private UserSummaryDTO summary;
    private List<UserResponseDTO> users;
}