package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Subject-wise performance bar chart data.
 * Shows cumulative correct/wrong/unattempted per subject across all attempts.
 * avgTime = average time spent on this subject in minutes (last 5 tests).
 * Subjects are dynamic — never hardcoded, always from DB.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SubjectPerformanceDTO {
    private Long subjectId;
    private String subject;
    private Integer avgCorrect;
    private Integer avgWrong;
    private Integer avgUnattempted;
    private Integer avgTime;
}