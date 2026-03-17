package com.interactive_learning_portal.backend.notes.dto;

import com.interactive_learning_portal.backend.notes.enums.NoteType;
import lombok.Data;

@Data
public class NoteRequest {


    private String title;
    private String content;
    private NoteType type;

    private Long videoId;
    private Long topicId;
    private Integer videoTimestamp;
    private Long sessionId;
}
