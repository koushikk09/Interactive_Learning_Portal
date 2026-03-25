/** Author name: Emireddy Roshini
 * DTO (Data Transfer Object) representing a subject along with the count of
 * unread teacher responses.
 */
package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubjectWithUnreadDTO {
    private Long subjectId;
    private String subjectName;
    private Long unreadCount;   // unread teacher responses across this subject
}