package com.interactive_learning_portal.backend.doubtbot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateResponseRequest {

    @NotNull(message = "Doubt ID is required")
    private Long doubtId;
    @NotNull(message = "Teacher ID is required")
    private Long teacherId;
    @NotBlank(message = "Response text is required")
    private String responseText;

    private Long relatedVideoId;  // from coursemanagement

    private Long relatedTopicId;  // from coursemanagement
}