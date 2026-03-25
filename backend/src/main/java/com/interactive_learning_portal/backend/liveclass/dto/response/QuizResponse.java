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
 * Purpose: Gets quiz id.
 * Inputs: None
 * Output: Long
 */
    public Long getQuizId() {
        return quizId;
    }

/**
 * Purpose: Sets quiz id.
 * Inputs: Long quizId
 * Output: void
 */
    public void setQuizId(Long quizId) {
        this.quizId = quizId;
    }

/**
 * Purpose: Gets title.
 * Inputs: None
 * Output: String
 */
    public String getTitle() {
        return title;
    }

/**
 * Purpose: Sets title.
 * Inputs: String title
 * Output: void
 */
    public void setTitle(String title) {
        this.title = title;
    }

/**
 * Purpose: Gets total marks.
 * Inputs: None
 * Output: Integer
 */
    public Integer getTotalMarks() {
        return totalMarks;
    }

/**
 * Purpose: Sets total marks.
 * Inputs: Integer totalMarks
 * Output: void
 */
    public void setTotalMarks(Integer totalMarks) {
        this.totalMarks = totalMarks;
    }

/**
 * Purpose: Gets duration minutes.
 * Inputs: None
 * Output: Integer
 */
    public Integer getDurationMinutes() {
        return durationMinutes;
    }

/**
 * Purpose: Sets duration minutes.
 * Inputs: Integer durationMinutes
 * Output: void
 */
    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

/**
 * Purpose: Checks active.
 * Inputs: None
 * Output: boolean
 */
    public boolean isActive() {
        return active;
    }

/**
 * Purpose: Sets active.
 * Inputs: boolean active
 * Output: void
 */
    public void setActive(boolean active) {
        this.active = active;
    }
}


