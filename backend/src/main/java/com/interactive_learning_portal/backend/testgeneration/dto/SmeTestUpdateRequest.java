package com.interactive_learning_portal.backend.testgeneration.dto;

public class SmeTestUpdateRequest {
    private String testName;
    private String instructions;
    private Long version;

    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}