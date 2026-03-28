package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

/**
 * Test tracking table — shows all past tests (ATTEMPTED + MISSED).
 * UPCOMING tests not included.
 * score = null for MISSED, attemptId = null for MISSED.
 * attemptId used by frontend for "View Report" navigation to Dashboard 1.
 */
@Data @NoArgsConstructor @AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TestTrackingDTO {

    private List<TestRow> tests;
    private Integer totalTests;  // ADD
    private Integer attempted;
    private Integer missed;

    @Data @NoArgsConstructor @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TestRow {
        private Long testId;
        private Long attemptId;
        private String testName;
        private String date;
        private String time;
        private BigDecimal score;
        private BigDecimal total;
        private String status;
    }
}