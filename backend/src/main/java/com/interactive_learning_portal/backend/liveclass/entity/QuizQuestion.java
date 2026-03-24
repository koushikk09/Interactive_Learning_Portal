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
@Table(name = "quiz_questions")
// Feature: Liveclass module component
public class QuizQuestion {

// Section: Fields and dependencies

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Column(name = "question_type", length = 30)
    private String questionType;

    @Column(name = "marks", nullable = false)
    private Integer marks;

    @PrePersist
    void onCreate() {
        if (questionType == null || questionType.isBlank()) {
            questionType = "MCQ";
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
    public Long getQuestionId() {
        return id;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long questionId
 * Output: void
 */
    public void setQuestionId(Long questionId) {
        this.id = questionId;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Quiz
 */
    public Quiz getQuiz() {
        return quiz;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Quiz quiz
 * Output: void
 */
    public void setQuiz(Quiz quiz) {
        this.quiz = quiz;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getQuizId() {
        return quiz != null ? quiz.getId() : null;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long quizId
 * Output: void
 */
    public void setQuizId(Long quizId) {
        if (quizId == null) {
            this.quiz = null;
            return;
        }
        if (this.quiz == null) {
            this.quiz = new Quiz();
        }
        this.quiz.setId(quizId);
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: String
 */
    public String getQuestionText() {
        return questionText;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: String questionText
 * Output: void
 */
    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: String
 */
    public String getQuestionType() {
        return questionType;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: String questionType
 * Output: void
 */
    public void setQuestionType(String questionType) {
        this.questionType = questionType;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Integer
 */
    public Integer getMarks() {
        return marks;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Integer marks
 * Output: void
 */
    public void setMarks(Integer marks) {
        this.marks = marks;
    }
}
