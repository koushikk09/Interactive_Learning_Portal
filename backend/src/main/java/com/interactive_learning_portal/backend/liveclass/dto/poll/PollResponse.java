/**
 * Author: B Tejaswini
 * Description: Response payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto.poll;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

// Feature: Liveclass module component
public class PollResponse {

// Section: Fields and dependencies
    private Long id;
    private Long liveClassId;
    private String question;
    private List<String> options;
    private Map<String, Long> votes;
    private Boolean active;
    private LocalDateTime createdAt;

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getId() {
        return id;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long id
 * Output: void
 */
    public void setId(Long id) {
        this.id = id;
    }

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

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Map<String, Long>
 */
    public Map<String, Long> getVotes() {
        return votes;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Map<String, Long> votes
 * Output: void
 */
    public void setVotes(Map<String, Long> votes) {
        this.votes = votes;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Boolean
 */
    public Boolean getActive() {
        return active;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Boolean active
 * Output: void
 */
    public void setActive(Boolean active) {
        this.active = active;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: LocalDateTime
 */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: LocalDateTime createdAt
 * Output: void
 */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

