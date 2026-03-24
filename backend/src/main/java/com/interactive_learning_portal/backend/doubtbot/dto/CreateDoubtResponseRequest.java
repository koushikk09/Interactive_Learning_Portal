/**
 * DTO (Data Transfer Object) for creating a response to an existing doubt/question in the system.
 *
 * Key points:
 * 1. `doubtId` identifies the doubt to which this response belongs. This is required.
 * 2. `responderId` and `responderRole` are NOT sent by the frontend.
 *    They are automatically resolved by the controller from the authenticated user's JWT
 *    (userId → studentId / teacherId) and set before passing to the service layer.
 * 3. `responseText` contains the content of the response and must not be blank.
 * 4. `relatedVideoId` and `relatedTopicId` are optional and can be used to link the response
 *    to a specific video or topic for additional context or reference.
 *
 * This DTO is typically used in controller request mappings when submitting a new response
 * to a doubt and can be validated with standard javax/jakarta validation annotations.
 */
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