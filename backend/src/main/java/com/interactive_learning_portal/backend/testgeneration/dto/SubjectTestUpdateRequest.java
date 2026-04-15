package com.interactive_learning_portal.backend.testgeneration.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Positive;

public class SubjectTestUpdateRequest {

    private String testName;
    private Long examId;
    private Long subjectId;

    @Positive(message = "durationMinutes must be greater than 0")
    private Integer durationMinutes;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public String getTestName() {
        return testName;
    }

    public void setTestName(String testName) {
        this.testName = testName;
    }

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
}
