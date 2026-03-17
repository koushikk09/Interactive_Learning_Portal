package com.interactive_learning_portal.backend.performanceanalytics.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SubjectBreakdownDTO {
    private Long subjectId;
    private String subjectName;

    private Integer questions;
    private Integer attempted;
    private Integer correct;
    private Integer incorrect;
    private Integer unattempted;

    private BigDecimal score;
    private BigDecimal maxScore;

    private BigDecimal accuracy;

    private Integer timeTakenSeconds;

    private BigDecimal avgTimePerQuestionSeconds;
}
