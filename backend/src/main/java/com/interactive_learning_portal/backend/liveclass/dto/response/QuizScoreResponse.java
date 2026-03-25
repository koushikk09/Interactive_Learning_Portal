/**
 * Author: B Tejaswini
 * Description: Response payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto.response;

// Feature: Liveclass module component
public class QuizScoreResponse {

// Section: Fields and dependencies

    private Long liveClassId;
    private Long quizId;
    private Long studentId;
    private Integer score;
    private Integer totalMarks;
    private Double percentage;

/**
 * Purpose: Sets percentage.
 * Inputs: None
 * Output: Long
 */
    public Long getLiveClassId() { return liveClassId; }
/**
 * Purpose: Sets percentage.
 * Inputs: Long liveClassId
 * Output: void
 */
    public void setLiveClassId(Long liveClassId) { this.liveClassId = liveClassId; }

/**
 * Purpose: Sets percentage.
 * Inputs: None
 * Output: Long
 */
    public Long getQuizId() { return quizId; }
/**
 * Purpose: Sets percentage.
 * Inputs: Long quizId
 * Output: void
 */
    public void setQuizId(Long quizId) { this.quizId = quizId; }

/**
 * Purpose: Sets percentage.
 * Inputs: None
 * Output: Long
 */
    public Long getStudentId() { return studentId; }
/**
 * Purpose: Sets percentage.
 * Inputs: Long studentId
 * Output: void
 */
    public void setStudentId(Long studentId) { this.studentId = studentId; }

/**
 * Purpose: Sets percentage.
 * Inputs: None
 * Output: Integer
 */
    public Integer getScore() { return score; }
/**
 * Purpose: Sets percentage.
 * Inputs: Integer score
 * Output: void
 */
    public void setScore(Integer score) { this.score = score; }

/**
 * Purpose: Sets percentage.
 * Inputs: None
 * Output: Integer
 */
    public Integer getTotalMarks() { return totalMarks; }
/**
 * Purpose: Sets percentage.
 * Inputs: Integer totalMarks
 * Output: void
 */
    public void setTotalMarks(Integer totalMarks) { this.totalMarks = totalMarks; }

/**
 * Purpose: Sets percentage.
 * Inputs: None
 * Output: Double
 */
    public Double getPercentage() { return percentage; }
/**
 * Purpose: Sets percentage.
 * Inputs: Double percentage
 * Output: void
 */
    public void setPercentage(Double percentage) { this.percentage = percentage; }
}
