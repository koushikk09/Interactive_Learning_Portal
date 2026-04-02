// ─── FILE: dto/CreateDoubtRequest.java ────────────────────────────────────────
package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Data;

@Data
public class CreateDoubtRequest {
    // resolved by controller from JWT — NOT sent by frontend
    private Long studentId;

    /** Which enrolled course this doubt belongs to */
    private Long courseId;
    private Long subjectId;
    private Long chapterId;    // optional
    private Long topicId;      // optional
    private String title;
    private String questionText;
}