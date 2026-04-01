package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DoubtSearchSuggestionDTO {
    private Long doubtId;
    private String title;
    private String createdAt;
}