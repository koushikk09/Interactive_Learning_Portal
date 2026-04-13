package com.interactive_learning_portal.backend.testgeneration.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class InstructorSubjectTestCreateRequest {

    @NotNull(message = "examId is required")
    public Long examId;

    @NotNull(message = "subjectId is required")
    public Long subjectId;

    @NotEmpty(message = "At least one questionId is required")
    public List<Long> questionIds;
}