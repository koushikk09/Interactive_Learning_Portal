package com.interactive_learning_portal.backend.doubtbot.dto;

import com.interactive_learning_portal.backend.doubtbot.entity.DoubtResponse;
import lombok.Data;

@Data
public class CreateDoubtResponseRequest {

    private Long doubtId;
    private Long responderId;      // teacher.id or student.id
    private DoubtResponse.ResponderRole responderRole;
    private String responseText;
    private Long relatedVideoId;   // optional
    private Long relatedTopicId;   // optional
}