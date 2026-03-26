package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

/**
 * Accuracy analysis section — two charts side by side.
 * subjectAccuracy: accuracy % per subject (bar chart).
 * difficultyAccuracy: accuracy % per difficulty level (bar chart).
 * All accuracy values are percentages (82 not 0.82).
 * difficulty level values: "Easy", "Medium", "Hard" — capitalized.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AccuracyAnalysisD2DTO {

    private List<SubjectAccuracy> subjectAccuracy;
    private List<DifficultyAccuracy> difficultyAccuracy;

    /** One bar in subject accuracy chart */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class SubjectAccuracy {
        private Long subjectId;
        private String subject;
        private BigDecimal accuracy;
    }

    /** One bar in difficulty accuracy chart */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class DifficultyAccuracy {
        // "Easy", "Medium", "Hard" — capitalized, never "EASY"
        private String level;
        private BigDecimal accuracy;
    }
}