/**
 * DTO (Data Transfer Object) representing a subject entry for frontend dropdowns.
 *
 * This object is used to display subjects in the doubt filtering UI and aggregate
 * related metadata.
 *
 * Key fields:
 * 1. `subjectName`: the display name shown in the frontend dropdown (e.g., "Chemistry").
 *
 * 2. `subjectIds`: list of all subject IDs that share this name.
 *    - Example: [3, 7] → Chemistry(JEE Mains) + Chemistry(JEE Advanced)
 *    - The frontend uses this list when filtering doubts by subject name, so doubts
 *      from multiple courses appear together under one dropdown entry.
 *
 * 3. `unreadCount`: sum of unread teacher responses across all subjects in this group,
 *    allowing the frontend to show notification badges.
 *
 * This DTO simplifies rendering dropdowns while maintaining backend-driven grouping
 * and unread counts.
 */
package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SubjectDropdownDTO {

    // The display name shown in the frontend dropdown  e.g. "Chemistry"
    private String subjectName;

    // ALL subject IDs that share this name
    // e.g. [3, 7]  →  Chemistry(JEE Mains) + Chemistry(JEE Advanced)
    // The frontend sends this list when filtering doubts by subject name,
    // so doubts from BOTH courses appear together under one dropdown entry.
    private List<Long> subjectIds;

    // Sum of unread teacher responses across ALL subjects in this group
    private Long unreadCount;
}