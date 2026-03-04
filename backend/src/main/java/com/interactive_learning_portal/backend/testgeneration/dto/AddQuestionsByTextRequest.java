package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

public class AddQuestionsByTextRequest {

    private List<String> questionTexts;

    public List<String> getQuestionTexts() {
        return questionTexts;
    }

    public void setQuestionTexts(List<String> questionTexts) {
        this.questionTexts = questionTexts;
    }
}
