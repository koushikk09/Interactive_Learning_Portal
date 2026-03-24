/**
 * DTO (Data Transfer Object) representing a subject along with the count of
 * unread teacher responses.
 *
 * Key fields:
 * 1. `subjectId`: unique identifier of the subject.
 * 2. `subjectName`: display name of the subject.
 * 3. `unreadCount`: number of unread teacher responses within this subject,
 *    used to show notification badges or alerts in the frontend.
 *
 * This DTO is primarily used for displaying subjects with pending/unread doubts.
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