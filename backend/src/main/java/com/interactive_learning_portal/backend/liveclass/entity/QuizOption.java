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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "quiz_options")
// Feature: Liveclass module component
public class QuizOption {

// Section: Fields and dependencies

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private QuizQuestion question;

    @Column(name = "option_text", nullable = false, length = 255)
    private String optionText;

    @Column(name = "is_correct", nullable = false)
    private Boolean isCorrect;

    @PrePersist
    void onCreate() {
        if (isCorrect == null) {
            isCorrect = false;
        }
    }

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
    public Long getOptionId() {
        return id;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long optionId
 * Output: void
 */
    public void setOptionId(Long optionId) {
        this.id = optionId;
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
 * Output: String
 */
    public String getOptionText() {
        return optionText;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: String optionText
 * Output: void
 */
    public void setOptionText(String optionText) {
        this.optionText = optionText;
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
