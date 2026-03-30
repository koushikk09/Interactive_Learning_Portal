package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

/**
 * Score trend chart data for Dashboard 2.
 * Shows last N test scores as a line/area chart.
 * When subjectId filter active — shows subject marks per test instead of overall score.
 * averageScore = avg of scores shown in trend only (not all-time avg).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ScoreTrendDTO {

    private List<TrendPoint> trend;
    private BigDecimal averageScore;
    private BigDecimal highestScore;
    private BigDecimal lowestScore;

    /**
     * Single point on the score trend chart.
     * attemptId used for "View Report" navigation to Dashboard 1.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TrendPoint {
        private Long attemptId;
        private Long testId;
        private String testName;
        private BigDecimal score;
        private BigDecimal maxScore;
        private String attemptDate;
    }
}
