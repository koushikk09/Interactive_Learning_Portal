/**
 * Author: B Tejaswini
 * Description: Request payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto.poll;

// Feature: Liveclass module component
public class PollVoteRequest {

// Section: Fields and dependencies
    private Long studentId;
    private String option;

/**
 * Purpose: Gets student id.
 * Inputs: None
 * Output: Long
 */
    public Long getStudentId() {
        return studentId;
    }

/**
 * Purpose: Sets student id.
 * Inputs: Long studentId
 * Output: void
 */
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

/**
 * Purpose: Gets option.
 * Inputs: None
 * Output: String
 */
    public String getOption() {
        return option;
    }

/**
 * Purpose: Sets option.
 * Inputs: String option
 * Output: void
 */
    public void setOption(String option) {
        this.option = option;
    }
}

