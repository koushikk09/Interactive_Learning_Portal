/**
 * DTO (Data Transfer Object) for creating a new doubt/question in the system.
 *
 * This object represents the data required to submit a doubt from the frontend or API.
 *
 * Key points:
 * 1. `studentId` is NOT sent by the frontend; it is extracted from the authenticated user's JWT
 *    in the controller and set here before passing to the service layer.
 * 2. `subjectId` is required and represents the subject to which the doubt belongs.
 * 3. `chapterId` and `topicId` are optional and can be used to further categorize the doubt
 *    within a subject.
 * 4. `title` is the short descriptive title of the doubt and must not be blank.
 * 5. `questionText` is the detailed content of the doubt and must not be blank.
 *
 * This DTO can be used in controller request mappings and validated using standard
 * javax/jakarta validation annotations.
 */
package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Data;

@Data
public class CreateDoubtRequest {

    // NOTE: studentId is NO LONGER sent by the frontend.
    // It is resolved by the controller from the JWT token and injected here
    // before the request is passed to the service.
    private Long studentId;

    private Long subjectId;
    private Long chapterId;    // optional
    private Long topicId;      // optional
    private String title;
    private String questionText;
}