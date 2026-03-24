/**
 * Author: B Tejaswini
 * Description: Request payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

// Feature: Liveclass module component
public class SubmitQuizRequest {

// Section: Fields and dependencies

    @NotNull
    @Valid
    private List<Answer> answers;

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: List<Answer>
 */
    public List<Answer> getAnswers() { return answers; }
/**
 * Purpose: Sets the provided value.
 * Inputs: List<Answer> answers
 * Output: void
 */
    public void setAnswers(List<Answer> answers) { this.answers = answers; }

    public static class Answer {
        @NotNull
        @Positive
        private Long questionId;

        @NotNull
        @Positive
        private Long selectedOptionId;

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
        public Long getQuestionId() { return questionId; }
/**
 * Purpose: Sets the provided value.
 * Inputs: Long questionId
 * Output: void
 */
        public void setQuestionId(Long questionId) { this.questionId = questionId; }
/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
        public Long getSelectedOptionId() { return selectedOptionId; }
/**
 * Purpose: Sets the provided value.
 * Inputs: Long selectedOptionId
 * Output: void
 */
        public void setSelectedOptionId(Long selectedOptionId) { this.selectedOptionId = selectedOptionId; }
    }
}


