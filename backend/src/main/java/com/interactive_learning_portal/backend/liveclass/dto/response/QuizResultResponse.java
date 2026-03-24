/**
 * Author: B Tejaswini
 * Description: Response payload for liveclass APIs.
 */

package com.interactive_learning_portal.backend.liveclass.dto.response;

import java.time.LocalDateTime;

// Feature: Liveclass module component
public class QuizResultResponse {

// Section: Fields and dependencies

    private Long attemptId;
    private Long quizId;
    private Long studentId;
    private Integer score;
    private Integer totalMarks;
    private Double percentage;
    private LocalDateTime submittedAt;

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getAttemptId() { return attemptId; }
/**
 * Purpose: Sets the provided value.
 * Inputs: Long attemptId
 * Output: void
 */
    public void setAttemptId(Long attemptId) { this.attemptId = attemptId; }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getQuizId() { return quizId; }
/**
 * Purpose: Sets the provided value.
 * Inputs: Long quizId
 * Output: void
 */
    public void setQuizId(Long quizId) { this.quizId = quizId; }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getStudentId() { return studentId; }
/**
 * Purpose: Sets the provided value.
 * Inputs: Long studentId
 * Output: void
 */
    public void setStudentId(Long studentId) { this.studentId = studentId; }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Integer
 */
    public Integer getScore() { return score; }
/**
 * Purpose: Sets the provided value.
 * Inputs: Integer score
 * Output: void
 */
    public void setScore(Integer score) { this.score = score; }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Integer
 */
    public Integer getTotalMarks() { return totalMarks; }
/**
 * Purpose: Sets the provided value.
 * Inputs: Integer totalMarks
 * Output: void
 */
    public void setTotalMarks(Integer totalMarks) { this.totalMarks = totalMarks; }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Double
 */
    public Double getPercentage() { return percentage; }
/**
 * Purpose: Sets the provided value.
 * Inputs: Double percentage
 * Output: void
 */
    public void setPercentage(Double percentage) { this.percentage = percentage; }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: LocalDateTime
 */
    public LocalDateTime getSubmittedAt() { return submittedAt; }
/**
 * Purpose: Sets the provided value.
 * Inputs: LocalDateTime submittedAt
 * Output: void
 */
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
}


