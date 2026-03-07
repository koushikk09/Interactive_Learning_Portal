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
public class QuizAnswer {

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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAnswerId() {
        return id;
    }

    public void setAnswerId(Long answerId) {
        this.id = answerId;
    }

    public QuizAttempt getAttempt() {
        return attempt;
    }

    public void setAttempt(QuizAttempt attempt) {
        this.attempt = attempt;
    }

    public Long getAttemptId() {
        return attempt != null ? attempt.getId() : null;
    }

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

    public QuizQuestion getQuestion() {
        return question;
    }

    public void setQuestion(QuizQuestion question) {
        this.question = question;
    }

    public Long getQuestionId() {
        return question != null ? question.getId() : null;
    }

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

    public QuizOption getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(QuizOption selectedOption) {
        this.selectedOption = selectedOption;
    }

    public Long getSelectedOptionId() {
        return selectedOption != null ? selectedOption.getId() : null;
    }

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

    public Boolean getIsCorrect() {
        return isCorrect;
    }

    public void setIsCorrect(Boolean correct) {
        isCorrect = correct;
    }
}
