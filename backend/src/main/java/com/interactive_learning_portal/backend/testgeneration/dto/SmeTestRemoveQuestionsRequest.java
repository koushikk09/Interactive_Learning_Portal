/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines request and response payloads for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

public class SmeTestRemoveQuestionsRequest {
    private List<Long> questionIds;
    private Long version;

    public List<Long> getQuestionIds() { return questionIds; }
    public void setQuestionIds(List<Long> questionIds) { this.questionIds = questionIds; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}
