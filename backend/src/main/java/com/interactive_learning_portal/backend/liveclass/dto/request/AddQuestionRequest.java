/**
 * Author: B Tejaswini
 * Description: Request payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

// Feature: Liveclass module component
public class AddQuestionRequest {

// Section: Fields and dependencies

    @NotBlank
    private String questionText;

    private String questionType;

    @NotNull
    @Positive
    private Integer marks;

    @NotEmpty
    @Valid
    private List<OptionRequest> options;

/**
 * Purpose: Sets is correct.
 * Inputs: None
 * Output: String
 */
    public String getQuestionText() { return questionText; }
/**
 * Purpose: Sets is correct.
 * Inputs: String questionText
 * Output: void
 */
    public void setQuestionText(String questionText) { this.questionText = questionText; }
/**
 * Purpose: Sets is correct.
 * Inputs: None
 * Output: String
 */
    public String getQuestionType() { return questionType; }
/**
 * Purpose: Sets is correct.
 * Inputs: String questionType
 * Output: void
 */
    public void setQuestionType(String questionType) { this.questionType = questionType; }
/**
 * Purpose: Sets is correct.
 * Inputs: None
 * Output: Integer
 */
    public Integer getMarks() { return marks; }
/**
 * Purpose: Sets is correct.
 * Inputs: Integer marks
 * Output: void
 */
    public void setMarks(Integer marks) { this.marks = marks; }
/**
 * Purpose: Sets is correct.
 * Inputs: None
 * Output: List<OptionRequest>
 */
    public List<OptionRequest> getOptions() { return options; }
/**
 * Purpose: Sets is correct.
 * Inputs: List<OptionRequest> options
 * Output: void
 */
    public void setOptions(List<OptionRequest> options) { this.options = options; }

    public static class OptionRequest {
        @NotBlank
        private String optionText;

        @NotNull
        private Boolean isCorrect;

/**
 * Purpose: Sets is correct.
 * Inputs: None
 * Output: String
 */
        public String getOptionText() { return optionText; }
/**
 * Purpose: Sets is correct.
 * Inputs: String optionText
 * Output: void
 */
        public void setOptionText(String optionText) { this.optionText = optionText; }
/**
 * Purpose: Sets is correct.
 * Inputs: None
 * Output: Boolean
 */
        public Boolean getIsCorrect() { return isCorrect; }
/**
 * Purpose: Sets is correct.
 * Inputs: Boolean isCorrect
 * Output: void
 */
        public void setIsCorrect(Boolean isCorrect) { this.isCorrect = isCorrect; }
    }
}


