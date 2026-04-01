/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Lightweight student-facing SME test summary.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

import java.time.LocalDateTime;
import com.interactive_learning_portal.backend.testgeneration.enums.SmeTestStatus;

public class SmeStudentTestSummaryView {
    private Long testId;
    private String testName;
    private String examCode;
    private SmeTestStatus status;
    private Integer durationMinutes;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private String timezone;

    public SmeStudentTestSummaryView(Long testId,
                                     String testName,
                                     String examCode,
                                     SmeTestStatus status,
                                     Integer durationMinutes,
                                     LocalDateTime startAt,
                                     LocalDateTime endAt,
                                     String timezone) {
        this.testId = testId;
        this.testName = testName;
        this.examCode = examCode;
        this.status = status;
        this.durationMinutes = durationMinutes;
        this.startAt = startAt;
        this.endAt = endAt;
        this.timezone = timezone;
    }

    public Long getTestId() {
        return testId;
    }

    public void setTestId(Long testId) {
        this.testId = testId;
    }

    public String getTestName() {
        return testName;
    }

    public void setTestName(String testName) {
        this.testName = testName;
    }

    public String getExamCode() {
        return examCode;
    }

    public void setExamCode(String examCode) {
        this.examCode = examCode;
    }

    public SmeTestStatus getStatus() {
        return status;
    }

    public void setStatus(SmeTestStatus status) {
        this.status = status;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public LocalDateTime getStartAt() {
        return startAt;
    }

    public void setStartAt(LocalDateTime startAt) {
        this.startAt = startAt;
    }

    public LocalDateTime getEndAt() {
        return endAt;
    }

    public void setEndAt(LocalDateTime endAt) {
        this.endAt = endAt;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }
}
