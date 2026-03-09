package com.interactive_learning_portal.backend.doubtmodule.dto;

import com.interactive_learning_portal.backend.doubtmodule.entity.DoubtStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class DoubtResponseDTO {

    private Long id;
    private Long studentId;
    private String studentName;
    private Long subjectId;
    private String subjectName;
    private Long courseId;
    private String courseTitle;
    private Long chapterId;
    private String chapterName;
    private Long topicId;
    private String topicName;
    private String title;
    private String questionText;
    private DoubtStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;

    /** Attachments the student uploaded with the question */
    private List<AttachmentDTO> attachments;

    /** Full conversation thread */
    private List<ResponseThreadDTO> responses;

    @Data
    public static class AttachmentDTO {
        private Long id;
        private String fileUrl;
        private String fileType;
        private Integer fileSizeKb;
    }

    @Data
    public static class ResponseThreadDTO {
        private Long id;
        private Long responderId;
        private String responderRole;  // "TEACHER" or "STUDENT"
        private String responseText;
        private Long relatedVideoId;
        private Boolean isHelpful;
        private Boolean isRead;
        private LocalDateTime createdAt;
        private List<AttachmentDTO> attachments;
    }
}