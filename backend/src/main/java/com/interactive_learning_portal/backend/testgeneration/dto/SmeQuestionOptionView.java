/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines request and response payloads for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

public class SmeQuestionOptionView {
    private Long optionId;
    private String optionText;
    private String optionImageUrl;
    private boolean correct;

    public Long getOptionId() { return optionId; }
    public void setOptionId(Long optionId) { this.optionId = optionId; }

    public String getOptionText() { return optionText; }
    public void setOptionText(String optionText) { this.optionText = optionText; }

    public String getOptionImageUrl() { return optionImageUrl; }
    public void setOptionImageUrl(String optionImageUrl) { this.optionImageUrl = optionImageUrl; }

    public boolean isCorrect() { return correct; }
    public void setCorrect(boolean correct) { this.correct = correct; }
}
