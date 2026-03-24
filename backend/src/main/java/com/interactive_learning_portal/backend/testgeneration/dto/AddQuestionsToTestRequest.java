/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines request and response payloads for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

public class AddQuestionsToTestRequest {

    private Long testId;
    private List<Long> questionIds;

    public Long getTestId() { return testId; }
    public void setTestId(Long testId) { this.testId = testId; }

    public List<Long> getQuestionIds() { return questionIds; }
    public void setQuestionIds(List<Long> questionIds) {
        this.questionIds = questionIds;
    }
}
