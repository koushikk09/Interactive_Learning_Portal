// ─── FILE: dto/SubjectDropdownDTO.java ───────────────────────────────────────
package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Second dropdown — subjects within a selected course.
 * unreadCount: unread teacher responses for this subject (student side only).
 */
@Data
@Builder
public class SubjectDropdownDTO {
    private Long   subjectId;
    private String subjectName;
    private Long   unreadCount;   // 0 for teacher side
}