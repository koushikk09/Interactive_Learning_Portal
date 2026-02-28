package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoubtDTO {

    private Long id;

    // Student info (from authnotes)
    private Long studentId;
    private String studentName;

    private Long courseId;
    // Course management references
    private Long subjectId;
    private String subjectName;

    private Long chapterId;
    private String chapterName;

    private Long topicId;
    private String topicName;

    private String title;
    private String questionText;

    private String status; // DoubtStatus enum

    private Boolean resolved;
    private LocalDateTime resolvedAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<DoubtAttachmentDTO> attachments;
    private List<DoubtResponseDTO> responses;

    private Long unreadResponseCount;
    private Long totalResponseCount;
}