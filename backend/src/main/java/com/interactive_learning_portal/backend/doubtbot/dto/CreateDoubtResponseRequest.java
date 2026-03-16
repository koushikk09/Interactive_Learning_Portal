package com.interactive_learning_portal.backend.doubtbot.dto;

import com.interactive_learning_portal.backend.doubtbot.entity.DoubtResponse;
import lombok.Data;

@Data
public class CreateDoubtResponseRequest {

    private Long doubtId;

    // NOTE: responderId and responderRole are NO LONGER sent by the frontend.
    // They are resolved by the controller from the JWT token (userId → studentId / teacherId)
    // and injected here before being passed to the service.
    private Long responderId;
    private DoubtResponse.ResponderRole responderRole;

    private String responseText;
    private Long relatedVideoId;   // optional
    private Long relatedTopicId;   // optional
}