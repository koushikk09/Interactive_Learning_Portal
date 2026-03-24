/**
 * Author: B Tejaswini
 * Description: Response payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto.response;

// Feature: Liveclass module component
public class QuizResponse {

// Section: Fields and dependencies

    private Long quizId;
    private String title;
    private Integer totalMarks;
    private Integer durationMinutes;
    private boolean active;

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getQuizId() {
        return quizId;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long quizId
 * Output: void
 */
    public void setQuizId(Long quizId) {
        this.quizId = quizId;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: String
 */
    public String getTitle() {
        return title;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: String title
 * Output: void
 */
    public void setTitle(String title) {
        this.title = title;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Integer
 */
    public Integer getTotalMarks() {
        return totalMarks;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Integer totalMarks
 * Output: void
 */
    public void setTotalMarks(Integer totalMarks) {
        this.totalMarks = totalMarks;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Integer
 */
    public Integer getDurationMinutes() {
        return durationMinutes;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Integer durationMinutes
 * Output: void
 */
    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

/**
 * Purpose: Checks the current state.
 * Inputs: None
 * Output: boolean
 */
    public boolean isActive() {
        return active;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: boolean active
 * Output: void
 */
    public void setActive(boolean active) {
        this.active = active;
    }
}


