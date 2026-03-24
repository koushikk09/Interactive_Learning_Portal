/**
 * Author: B Tejaswini
 * Description: JPA entity mapping for liveclass data.
 */

package com.interactive_learning_portal.backend.liveclass.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "quiz_answers")
// Feature: Liveclass module component
public class QuizAnswer {

// Section: Fields and dependencies

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "attempt_id", nullable = false)
    private QuizAttempt attempt;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private QuizQuestion question;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "selected_option_id")
    private QuizOption selectedOption;

    @Column(name = "is_correct")
    private Boolean isCorrect;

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
    public Long getAnswerId() {
        return id;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long answerId
 * Output: void
 */
    public void setAnswerId(Long answerId) {
        this.id = answerId;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: QuizAttempt
 */
    public QuizAttempt getAttempt() {
        return attempt;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: QuizAttempt attempt
 * Output: void
 */
    public void setAttempt(QuizAttempt attempt) {
        this.attempt = attempt;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getAttemptId() {
        return attempt != null ? attempt.getId() : null;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long attemptId
 * Output: void
 */
    public void setAttemptId(Long attemptId) {
        if (attemptId == null) {
            this.attempt = null;
            return;
        }
        if (this.attempt == null) {
            this.attempt = new QuizAttempt();
        }
        this.attempt.setId(attemptId);
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: QuizQuestion
 */
    public QuizQuestion getQuestion() {
        return question;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: QuizQuestion question
 * Output: void
 */
    public void setQuestion(QuizQuestion question) {
        this.question = question;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getQuestionId() {
        return question != null ? question.getId() : null;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long questionId
 * Output: void
 */
    public void setQuestionId(Long questionId) {
        if (questionId == null) {
            this.question = null;
            return;
        }
        if (this.question == null) {
            this.question = new QuizQuestion();
        }
        this.question.setId(questionId);
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: QuizOption
 */
    public QuizOption getSelectedOption() {
        return selectedOption;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: QuizOption selectedOption
 * Output: void
 */
    public void setSelectedOption(QuizOption selectedOption) {
        this.selectedOption = selectedOption;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getSelectedOptionId() {
        return selectedOption != null ? selectedOption.getId() : null;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long selectedOptionId
 * Output: void
 */
    public void setSelectedOptionId(Long selectedOptionId) {
        if (selectedOptionId == null) {
            this.selectedOption = null;
            return;
        }
        if (this.selectedOption == null) {
            this.selectedOption = new QuizOption();
        }
        this.selectedOption.setId(selectedOptionId);
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Boolean
 */
    public Boolean getIsCorrect() {
        return isCorrect;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Boolean correct
 * Output: void
 */
    public void setIsCorrect(Boolean correct) {
        isCorrect = correct;
    }
}
