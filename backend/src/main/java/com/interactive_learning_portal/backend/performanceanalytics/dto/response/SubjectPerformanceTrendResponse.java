package com.interactive_learning_portal.backend.performanceanalytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubjectPerformanceTrendResponse {

    /** Month label e.g. "Jan", "Feb", "Mar" */
    private String month;

    /** Year e.g. 2024 */
    private int year;

    /** Average percentage score for the month across all students */
    private double averageScore;

    /** Number of test attempts in this month */
    private int testAttempts;
}
