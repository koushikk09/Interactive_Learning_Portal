package com.interactive_learning_portal.backend.performanceanalytics.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SummaryDTO {

    private BigDecimal score;
    private BigDecimal maxScore;
    private BigDecimal percentage;

    // Null until rank job runs after test window closes
    private Integer rank;
    private BigDecimal percentile;
    private Integer totalStudentsAppeared;

    private Integer timeTakenSeconds;
    private BigDecimal avgTimePerQuestionSeconds;

    private Integer totalQuestions;
    private Integer attempted;
    private Integer correct;
    private Integer incorrect;
    private Integer unattempted;

    private BigDecimal accuracy;
}
