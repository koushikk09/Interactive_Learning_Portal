package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

/**
 * Difficulty distribution — easy/medium/hard breakdown.
 * Each level has total questions, correct count and accuracy %.
 * Used in both overall dashboard and subject drilldown.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DifficultyDistributionDetailDTO {

    private DifficultyLevel easy;
    private DifficultyLevel medium;
    private DifficultyLevel hard;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class DifficultyLevel {
        private Integer total;
        private Integer correct;
        private BigDecimal accuracy;
    }
}