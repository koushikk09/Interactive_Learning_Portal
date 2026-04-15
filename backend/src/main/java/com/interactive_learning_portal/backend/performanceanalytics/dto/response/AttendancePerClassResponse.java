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
public class AttendancePerClassResponse {

    /** Display label, e.g. "Week 1", "Week 2" or ISO date */
    private String label;

    /** Scheduled date-time of the live class */
    private LocalDateTime scheduledAt;

    /** Live class title / topic */
    private String title;

    /** Number of students who attended */
    private int attended;

    /** Total enrolled students at the time */
    private int totalEnrolled;

    /** Attendance percentage (attended / totalEnrolled * 100) */
    private double attendancePercentage;

    /** Maximum attendance in the window (for chart 95%Max badge) */
    private double maxPercentage;
}
