package com.interactive_learning_portal.backend.doubtbot.dto;

import com.interactive_learning_portal.backend.doubtbot.entity.Doubt;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class DoubtDTO {

    private Long id;

    private Long studentId;
    private String studentName;        // resolved from StudentService
    private String studentImageUrl;

    private Long subjectId;
    private String subjectName;        // resolved from SubjectService

    private Long chapterId;
    private Long topicId;

    private String title;
    private String questionText;

    private Doubt.DoubtStatus status;
    private Boolean resolved;
    private LocalDateTime resolvedAt;

    private List<DoubtAttachmentDTO> attachments;
    private List<DoubtResponseDTO> responses;   // null unless fetching full detail

    private Long unreadResponseCount;  // only teacher responses, not read yet

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}