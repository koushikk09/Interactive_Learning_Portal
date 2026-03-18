package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ScoreTrendPointDTO {

    private Long attemptId;
    private Long testId;
    private String testName;

    // Overall score when no subject filter
    // Subject marks when subjectId filter active
    private BigDecimal score;
    private BigDecimal maxScore;
    private BigDecimal percentage;

    private String attemptDate;
}