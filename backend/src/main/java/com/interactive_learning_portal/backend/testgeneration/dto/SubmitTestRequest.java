/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines request and response payloads for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

public class SubmitTestRequest {

    private List<SubmittedAnswer> answers;

    public List<SubmittedAnswer> getAnswers() {
        return answers;
    }

    public void setAnswers(List<SubmittedAnswer> answers) {
        this.answers = answers;
    }

    public static class SubmittedAnswer {
        private Long attemptQuestionId;
        private Long selectedOptionId;
        private List<Long> selectedOptionIds;
        private String numericalAnswer;

        public Long getAttemptQuestionId() {
            return attemptQuestionId;
        }

        public void setAttemptQuestionId(Long attemptQuestionId) {
            this.attemptQuestionId = attemptQuestionId;
        }

        public Long getSelectedOptionId() {
            return selectedOptionId;
        }

        public void setSelectedOptionId(Long selectedOptionId) {
            this.selectedOptionId = selectedOptionId;
        }

        public List<Long> getSelectedOptionIds() {
            return selectedOptionIds;
        }

        public void setSelectedOptionIds(List<Long> selectedOptionIds) {
            this.selectedOptionIds = selectedOptionIds;
        }

        public String getNumericalAnswer() {
            return numericalAnswer;
        }

        public void setNumericalAnswer(String numericalAnswer) {
            this.numericalAnswer = numericalAnswer;
        }
    }
}
