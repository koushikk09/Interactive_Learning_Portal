/**
 * Author: B Tejaswini
 * Description: Response payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto.response;

import java.util.List;

// Feature: Liveclass module component
public class QuestionResponse {

// Section: Fields and dependencies

    private Long questionId;
    private String questionText;
    private String questionType;
    private Integer marks;
    private List<OptionResponse> options;

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getQuestionId() {
        return questionId;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long questionId
 * Output: void
 */
    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: String
 */
    public String getQuestionText() {
        return questionText;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: String questionText
 * Output: void
 */
    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: String
 */
    public String getQuestionType() {
        return questionType;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: String questionType
 * Output: void
 */
    public void setQuestionType(String questionType) {
        this.questionType = questionType;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Integer
 */
    public Integer getMarks() {
        return marks;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Integer marks
 * Output: void
 */
    public void setMarks(Integer marks) {
        this.marks = marks;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: List<OptionResponse>
 */
    public List<OptionResponse> getOptions() {
        return options;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: List<OptionResponse> options
 * Output: void
 */
    public void setOptions(List<OptionResponse> options) {
        this.options = options;
    }
}


