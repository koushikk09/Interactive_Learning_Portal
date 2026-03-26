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
 * Purpose: Gets id.
 * Inputs: None
 * Output: Long
 */
    public Long getId() {
        return id;
    }

/**
 * Purpose: Sets id.
 * Inputs: Long id
 * Output: void
 */
    public void setId(Long id) {
        this.id = id;
    }

/**
 * Purpose: Gets live class id.
 * Inputs: None
 * Output: Long
 */
    public Long getLiveClassId() {
        return liveClassId;
    }

/**
 * Purpose: Sets live class id.
 * Inputs: Long liveClassId
 * Output: void
 */
    public void setLiveClassId(Long liveClassId) {
        this.liveClassId = liveClassId;
    }

/**
 * Purpose: Gets question.
 * Inputs: None
 * Output: String
 */
    public String getQuestion() {
        return question;
    }

/**
 * Purpose: Sets question.
 * Inputs: String question
 * Output: void
 */
    public void setQuestion(String question) {
        this.question = question;
    }

/**
 * Purpose: Gets options.
 * Inputs: None
 * Output: List<String>
 */
    public List<String> getOptions() {
        return options;
    }

/**
 * Purpose: Sets options.
 * Inputs: List<String> options
 * Output: void
 */
    public void setOptions(List<String> options) {
        this.options = options;
    }

/**
 * Purpose: Gets votes.
 * Inputs: None
 * Output: Map<String, Long>
 */
    public Map<String, Long> getVotes() {
        return votes;
    }

/**
 * Purpose: Sets votes.
 * Inputs: Map<String, Long> votes
 * Output: void
 */
    public void setVotes(Map<String, Long> votes) {
        this.votes = votes;
    }

/**
 * Purpose: Gets active.
 * Inputs: None
 * Output: Boolean
 */
    public Boolean getActive() {
        return active;
    }

/**
 * Purpose: Sets active.
 * Inputs: Boolean active
 * Output: void
 */
    public void setActive(Boolean active) {
        this.active = active;
    }

/**
 * Purpose: Gets created at.
 * Inputs: None
 * Output: LocalDateTime
 */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

/**
 * Purpose: Sets created at.
 * Inputs: LocalDateTime createdAt
 * Output: void
 */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

