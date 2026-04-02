// ─── FILE: dto/CourseDropdownDTO.java ────────────────────────────────────────
package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Builder;
import lombok.Data;

/**
 * First dropdown shown to student/teacher.
 * Student → enrolled courses.
 * Teacher → assigned courses.
 */
@Data
@Builder
public class CourseDropdownDTO {
    private Long   courseId;
    private String courseTitle;
    private String thumbnailUrl;
}