package com.interactive_learning_portal.backend.testgeneration.dto;

public class SmeTestCreateRequest {
    private String testName;
    private String examCode;
    private String instructions;

    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }

    public String getExamCode() { return examCode; }
    public void setExamCode(String examCode) { this.examCode = examCode; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
}