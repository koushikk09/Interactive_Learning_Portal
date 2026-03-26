package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

/**
 * Test tracking table at the bottom of Dashboard 2.
 * Shows all published tests for this exam/course with attempt status.
 * ATTEMPTED = student submitted the test, score available.
 * MISSED = test window closed, no attempt by this student.
 * score is null for MISSED tests.
 * attemptId is null for MISSED tests — no "View Report" button shown.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TestTrackingDTO {

    private List<TestRow> tests;
    private Integer attempted;
    private Integer missed;

    /** One row in the test tracking table */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TestRow {
        private Long testId;
        private Long attemptId;      // null if MISSED
        private String testName;
        private String date;
        private String time;
        private BigDecimal score;    // null if MISSED
        private BigDecimal total;
        private String status;       // "ATTEMPTED" or "MISSED"
    }
}