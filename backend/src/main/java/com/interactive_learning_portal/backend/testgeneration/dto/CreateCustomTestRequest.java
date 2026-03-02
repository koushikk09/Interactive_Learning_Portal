package com.interactive_learning_portal.backend.testgeneration.dto;

import com.interactive_learning_portal.backend.testgeneration.enums.Difficulty;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateCustomTestRequest {

    @NotBlank(message = "testName is required")
    private String testName;

    @NotNull(message = "subjectId is required")
    private Long subjectId;

    @NotNull(message = "topicId is required")
    private Long topicId;

    @NotNull(message = "chapterId is required")
    private Long chapterId;

    @NotNull(message = "difficulty is required")
    private Difficulty difficulty;

    @NotNull(message = "questionCount is required")
    @Min(value = 1, message = "questionCount must be at least 1")
    private Integer questionCount;

    @NotNull(message = "durationMinutes is required")
    @Min(value = 1, message = "durationMinutes must be at least 1")
    private Integer durationMinutes;

    public String getTestName() {
        return testName;
    }

    public void setTestName(String testName) {
        this.testName = testName;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public Long getTopicId() {
        return topicId;
    }

    public void setTopicId(Long topicId) {
        this.topicId = topicId;
    }

    public Long getChapterId() {
        return chapterId;
    }

    public void setChapterId(Long chapterId) {
        this.chapterId = chapterId;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public Integer getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(Integer questionCount) {
        this.questionCount = questionCount;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}
