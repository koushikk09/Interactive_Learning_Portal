/** Author name: Emireddy Roshini
 * DTO (Data Transfer Object) representing a response to a doubt/question.
 *
 * This object is used to transfer response data between the backend and frontend or API responses.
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