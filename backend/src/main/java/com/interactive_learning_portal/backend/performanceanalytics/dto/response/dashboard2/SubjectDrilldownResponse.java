package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

/**
 * Root response for Subject Drilldown — opened when student clicks
 * "View Subject Detailed Analytics" from Dashboard 2.
 * Shows deep dive into one subject across all attempts.
 * sectionBreakdown.visible = true only for multi-section exams (JEE/Manipal).
 * chapterPerformance sorted weakest first (lowest accuracy at top).
 * testTracking shows subject-specific score per test, not overall score.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SubjectDrilldownResponse {

    private String subject;

    private Metrics metrics;
    private List<ScoreTrendDTO.TrendPoint> scoreTrend;
    private Performance performance;
    private DifficultyDistributionDetailDTO difficulty;    private AccuracyAnalysis accuracyAnalysis;
    private TimeAnalysis timeAnalysis;
    private List<WeakStrongAnalysisDTO.ChapterSummary> strongChapters;
    private List<WeakStrongAnalysisDTO.ChapterSummary> weakChapters;
    private List<TestRow> testTracking;

    /** Subject-level KPIs */
    @Data @NoArgsConstructor @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Metrics {
        private BigDecimal avgScore;
        private BigDecimal total;
        private BigDecimal accuracy;
        private Integer avgTime;
        private Integer questionsAttempted;
    }

    /** Correct/wrong/unattempted for this subject */
    @Data @NoArgsConstructor @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Performance {
        private Integer correct;
        private Integer wrong;
        private Integer unattempted;
    }

    /** Accuracy analysis for this subject only */
    @Data @NoArgsConstructor @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class AccuracyAnalysis {
        // Single overall accuracy % for this subject
        private BigDecimal subjectAccuracy;
        private List<AccuracyAnalysisD2DTO.DifficultyAccuracy> difficultyAccuracy;
    }

    /** Avg time per question for this subject */
    @Data @NoArgsConstructor @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TimeAnalysis {
        private BigDecimal avgTimePerQuestion;
    }

    /** One row in subject test tracking table */
    @Data @NoArgsConstructor @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TestRow {
        private Long testId;
        private Long attemptId;
        private String testName;
        private String date;
        private String time;
        private BigDecimal subjectScore;  // null if MISSED
        private BigDecimal total;
        private String status;
    }
}