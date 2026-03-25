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
 * Purpose: Gets question id.
 * Inputs: None
 * Output: Long
 */
    public Long getQuestionId() {
        return questionId;
    }

/**
 * Purpose: Sets question id.
 * Inputs: Long questionId
 * Output: void
 */
    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

/**
 * Purpose: Gets question text.
 * Inputs: None
 * Output: String
 */
    public String getQuestionText() {
        return questionText;
    }

/**
 * Purpose: Sets question text.
 * Inputs: String questionText
 * Output: void
 */
    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

/**
 * Purpose: Gets question type.
 * Inputs: None
 * Output: String
 */
    public String getQuestionType() {
        return questionType;
    }

/**
 * Purpose: Sets question type.
 * Inputs: String questionType
 * Output: void
 */
    public void setQuestionType(String questionType) {
        this.questionType = questionType;
    }

/**
 * Purpose: Gets marks.
 * Inputs: None
 * Output: Integer
 */
    public Integer getMarks() {
        return marks;
    }

/**
 * Purpose: Sets marks.
 * Inputs: Integer marks
 * Output: void
 */
    public void setMarks(Integer marks) {
        this.marks = marks;
    }

/**
 * Purpose: Gets options.
 * Inputs: None
 * Output: List<OptionResponse>
 */
    public List<OptionResponse> getOptions() {
        return options;
    }

/**
 * Purpose: Sets options.
 * Inputs: List<OptionResponse> options
 * Output: void
 */
    public void setOptions(List<OptionResponse> options) {
        this.options = options;
    }
}


