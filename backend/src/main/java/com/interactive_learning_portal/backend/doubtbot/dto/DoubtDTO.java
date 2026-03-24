/**
 * DTO (Data Transfer Object) representing a doubt/question along with its associated details.
 *
 * This object is used to transfer doubt data between backend and frontend or API responses.
 * It can represent both summary and full-detail views depending on the inclusion of responses.
 *
 * Key fields:
 * 1. Identification & Ownership:
 *    - `id`: unique identifier of the doubt.
 *    - `studentId`, `studentName`, `studentImageUrl`: information about the student who raised the doubt.
 *
 * 2. Categorization:
 *    - `subjectId`, `subjectName`: subject associated with the doubt.
 *    - `chapterId`, `topicId`: optional finer categorization within the subject.
 *
 * 3. Content:
 *    - `title`: short descriptive title of the doubt.
 *    - `questionText`: full description/content of the doubt.
 *
 * 4. Status:
 *    - `status`: current status of the doubt (e.g., OPEN, IN_PROGRESS, CLOSED).
 *    - `resolved`: boolean flag indicating whether the doubt is resolved.
 *    - `resolvedAt`: timestamp when the doubt was marked as resolved.
 *
 * 5. Attachments & Responses:
 *    - `attachments`: list of attachments related to the question itself (responseId = null).
 *    - `responses`: list of responses for the doubt; may be null in summary views.
 *
 * 6. Additional info:
 *    - `unreadResponseCount`: number of responses not yet viewed by the student/teacher.
 *    - `createdAt` and `updatedAt`: timestamps for auditing purposes.
 *
 * This DTO is designed to provide all necessary information for displaying a doubt
 * in both summary and detailed views in the frontend.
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