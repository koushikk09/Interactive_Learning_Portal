package com.interactive_learning_portal.backend.doubtbot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateDoubtRequest {
    private Long courseId;
    @NotNull(message = "Subject ID is required")
    private Long subjectId;

    private Long chapterId;

    private Long topicId;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Question text is required")
    private String questionText;
}