/** Author name: Emireddy Roshini
 * DTO (Data Transfer Object) representing a doubt/question along with its associated details.
 *
 * This object is used to transfer doubt data between backend and frontend or API responses.
 * It can represent both summary and full-detail views depending on the inclusion of responses.
 */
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

    private Long subjectId;
    private String subjectName;

    private Long chapterId;
    private Long topicId;

    private String title;
    private String questionText;

    private Doubt.DoubtStatus status;
    private Boolean resolved;
    private LocalDateTime resolvedAt;

    private List<AttachmentDTO> attachments;        // question attachments (responseId = null)
    private List<DoubtResponseDTO> responses;       // null unless full detail view

    private Long unreadResponseCount;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}