package com.interactive_learning_portal.backend.testgeneration.dto;

public class SmeTestQuestionAddRequest {
    private Long questionId;
    private String sectionName;

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public String getSectionName() { return sectionName; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }
}