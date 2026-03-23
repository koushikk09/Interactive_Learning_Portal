/**
 * DTO (Data Transfer Object) representing a response to a doubt/question.
 *
 * This object is used to transfer response data between the backend and frontend or API responses.
 *
 * Key fields:
 * 1. Identification:
 *    - `id`: unique identifier of the response.
 *    - `doubtId`: the ID of the doubt to which this response belongs.
 *
 * 2. Responder Info:
 *    - `responderId`: ID of the user who posted the response.
 *    - `responderRole`: role of the responder (STUDENT or TEACHER).
 *    - `responderName` and `responderImageUrl`: basic info for display purposes.
 *
 * 3. Content:
 *    - `responseText`: main content of the response.
 *    - `relatedVideoId` and `relatedTopicId`: optional references to related learning materials.
 *
 * 4. Status Flags:
 *    - `isHelpful`: indicates whether the response was marked as helpful.
 *    - `isRead`: indicates whether the recipient has read this response.
 *
 * 5. Attachments:
 *    - `attachments`: list of files attached to this response (responseId = this.id).
 *
 * 6. Timestamps:
 *    - `createdAt` and `updatedAt`: record creation and last update times.
 *
 * This DTO provides all information needed to display a response to a doubt
 * along with associated metadata and optional attachments.
 */
package com.interactive_learning_portal.backend.doubtbot.dto;

import com.interactive_learning_portal.backend.doubtbot.entity.DoubtResponse;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class DoubtResponseDTO {

    private Long id;
    private Long doubtId;

    private Long responderId;
    private DoubtResponse.ResponderRole responderRole;
    private String responderName;
    private String responderImageUrl;

    private String responseText;
    private Long relatedVideoId;
    private Long relatedTopicId;

    private Boolean isHelpful;
    private Boolean isRead;

    private List<AttachmentDTO> attachments;        // response attachments (responseId = this.id)

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}