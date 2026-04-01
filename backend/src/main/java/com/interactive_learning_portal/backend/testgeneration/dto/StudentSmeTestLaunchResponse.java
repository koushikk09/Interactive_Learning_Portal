/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Response returned when a student launches an SME test.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

public class StudentSmeTestLaunchResponse {
    private Long testId;
    private String testName;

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
}
