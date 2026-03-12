package com.interactive_learning_portal.backend.feedback.dto;

import com.interactive_learning_portal.backend.feedback.enums.FeedbackAdminStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdminStatusUpdateRequest {

    @NotNull(message = "Status is required")
    private FeedbackAdminStatus status;

    private String adminNotes;
}