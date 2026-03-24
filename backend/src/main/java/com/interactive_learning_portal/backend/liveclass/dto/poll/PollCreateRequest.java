/**
 * Author: B Tejaswini
 * Description: Request payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto.poll;

import java.util.List;

// Feature: Liveclass module component
public class PollCreateRequest {

// Section: Fields and dependencies
    private Long liveClassId;
    private String question;
    private List<String> options;

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getLiveClassId() {
        return liveClassId;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long liveClassId
 * Output: void
 */
    public void setLiveClassId(Long liveClassId) {
        this.liveClassId = liveClassId;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: String
 */
    public String getQuestion() {
        return question;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: String question
 * Output: void
 */
    public void setQuestion(String question) {
        this.question = question;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: List<String>
 */
    public List<String> getOptions() {
        return options;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: List<String> options
 * Output: void
 */
    public void setOptions(List<String> options) {
        this.options = options;
    }
}

