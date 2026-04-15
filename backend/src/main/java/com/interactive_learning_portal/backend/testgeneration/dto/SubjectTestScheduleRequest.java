package com.interactive_learning_portal.backend.testgeneration.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class SubjectTestScheduleRequest {

    @NotNull(message = "startTime is required")
    public LocalDateTime startTime;

    @NotNull(message = "endTime is required")
    public LocalDateTime endTime;
}