package com.interactive_learning_portal.backend.notes.dto;

import lombok.Data;

@Data
public class NoteRequest {
    private Long videoId;
    private Long topicId;
    private Integer videoTimestamp;

    private String title;
    private String content;
}
