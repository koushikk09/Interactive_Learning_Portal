// ─── FILE: dto/CreateDoubtResponseRequest.java ────────────────────────────────
package com.interactive_learning_portal.backend.doubtbot.dto;

import com.interactive_learning_portal.backend.doubtbot.entity.DoubtResponse;
import lombok.Data;

@Data
public class CreateDoubtResponseRequest {
    private Long doubtId;

    // resolved by controller from JWT — NOT sent by frontend
    private Long responderId;
    private DoubtResponse.ResponderRole responderRole;

    private String responseText;
    private Long relatedVideoId;
    private Long relatedTopicId;
}