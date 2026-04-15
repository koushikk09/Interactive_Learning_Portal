package com.interactive_learning_portal.backend.testgeneration.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class SubjectTestRemoveQuestionsRequest {

    @NotEmpty(message = "questionIds cannot be empty")
    public List<Long> questionIds;
}