/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines request DTO for scheduling instructor tests.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

public class ScheduleInstructorTestRequest {

    @NotNull(message = "startTime is required")
    private LocalDateTime startTime;

    @NotNull(message = "endTime is required")
    private LocalDateTime endTime;

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
}