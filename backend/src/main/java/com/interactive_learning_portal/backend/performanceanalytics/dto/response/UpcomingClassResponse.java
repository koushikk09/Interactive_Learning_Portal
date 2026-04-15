package com.interactive_learning_portal.backend.performanceanalytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpcomingClassResponse {

    private Long liveClassId;
    private String title;
    private String subjectName;
    private LocalDateTime scheduledAt;

    /** Human-readable label e.g. "Today, 10:00 AM" / "Tomorrow, 9:00 AM" */
    private String scheduledLabel;

    private int enrolledStudents;
}
