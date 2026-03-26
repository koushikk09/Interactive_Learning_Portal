package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

/**
 * Subject time analysis bar chart.
 * Shows avg time spent per subject in minutes — averaged across last 5 tests.
 * Used to identify which subjects the student spends most time on.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TimeAnalysisDTO {

    private List<SubjectTime> subjectTime;

    /** One bar in subject time chart */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class SubjectTime {
        private Long subjectId;
        private String subject;
        private Integer avgTime;
    }
}