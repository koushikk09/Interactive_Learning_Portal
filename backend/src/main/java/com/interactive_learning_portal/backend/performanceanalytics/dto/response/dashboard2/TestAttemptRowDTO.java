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
public class TestAttemptRowDTO {

    // null if MISSED
    private Long attemptId;

    private Long testId;
    private String testName;
    private String attemptDate;

    // null if MISSED
    private BigDecimal score;
    private BigDecimal maxScore;

    // COMPLETED or MISSED
    private String status;
}
