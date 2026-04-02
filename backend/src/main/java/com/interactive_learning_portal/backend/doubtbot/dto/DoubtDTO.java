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
    private String studentName;
    private String studentImageUrl;
    private Long teacherId;
    private String teacherName;
    private Long subjectId;
    private String subjectName;
    private Long courseId;
    private String courseTitle;
    private Long chapterId;
    private Long topicId;
    private String title;
    private String questionText;
    private Doubt.DoubtStatus status;
    private Boolean resolved;
    private LocalDateTime resolvedAt;
    private List<AttachmentDTO> attachments;
    private List<DoubtResponseDTO> responses;
    private Long unreadResponseCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String formattedCreatedDate; // For frontend display
}