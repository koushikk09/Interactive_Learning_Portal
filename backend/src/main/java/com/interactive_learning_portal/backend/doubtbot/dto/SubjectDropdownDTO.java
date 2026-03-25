/** Author name: Emireddy Roshini
 * DTO (Data Transfer Object) representing a subject entry for frontend dropdowns.
 *
 * This object is used to display subjects in the doubt filtering UI and aggregate
 * related metadata.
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