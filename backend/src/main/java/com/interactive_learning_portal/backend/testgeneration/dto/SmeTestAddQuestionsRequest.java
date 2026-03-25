/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines request and response payloads for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

public class SmeTestAddQuestionsRequest {
    private List<SmeTestQuestionAddRequest> questions;
    private Long version;

    public List<SmeTestQuestionAddRequest> getQuestions() { return questions; }
    public void setQuestions(List<SmeTestQuestionAddRequest> questions) { this.questions = questions; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}
