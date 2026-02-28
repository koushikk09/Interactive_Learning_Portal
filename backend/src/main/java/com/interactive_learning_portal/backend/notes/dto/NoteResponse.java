package com.interactive_learning_portal.backend.notes.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class NoteResponse {
    private Long id;
    private String title;
    private String content;

    private Long videoId;
    private Long topicId;
    private Integer videoTimestamp;

    private Boolean isFavorite;
    private LocalDateTime updatedAt;
}
