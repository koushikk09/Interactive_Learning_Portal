package com.interactive_learning_portal.backend.doubtmodule.dto;

import lombok.Data;

@Data
public class ReplyRequestDTO {
    private Long doubtId;
    private Long responderId;      // teachers.id or students.id
    private String responderRole;  // "TEACHER" or "STUDENT"
    private String responseText;
    private Long relatedVideoId;   // optional — teacher can tag a video
}