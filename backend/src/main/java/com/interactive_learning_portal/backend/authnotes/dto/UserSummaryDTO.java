package com.interactive_learning_portal.backend.authnotes.dto;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserSummaryDTO {
    private long totalUsers;
    private long activeUsers;
    private long pendingUsers;
}
