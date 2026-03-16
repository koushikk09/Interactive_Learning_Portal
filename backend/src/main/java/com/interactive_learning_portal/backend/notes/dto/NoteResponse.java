package com.interactive_learning_portal.backend.notes.dto;

import com.interactive_learning_portal.backend.notes.enums.NoteType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class NoteResponse {
    private Long id;
    private String title;
    private String content;
    private NoteType type;

    private Long videoId;
    private Long topicId;
    private Integer videoTimestamp;
    private Long sessionId;

    private Boolean isFavorite;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
