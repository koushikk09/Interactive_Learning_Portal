package com.interactive_learning_portal.backend.payment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateOrderRequest {

    @NotNull(message = "Course ID is required")
    private Long courseId;
}