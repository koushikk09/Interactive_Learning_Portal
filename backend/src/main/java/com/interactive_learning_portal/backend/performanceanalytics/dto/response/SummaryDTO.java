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

    // renamed from maxScore
    private BigDecimal total;

    private BigDecimal percentage;

    private Integer rank;
    private BigDecimal percentile;

    // renamed from totalStudentsAppeared
    private Integer totalStudents;

    // in minutes
    private Integer timeTaken;

    // test duration in minutes
    private Integer maxTime;

    private BigDecimal avgTimePerQuestionSeconds;

    private Integer totalQuestions;
    private Integer attempted;
    private Integer correct;
    private Integer incorrect;
    private Integer unattempted;
    private BigDecimal accuracy;
}