/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines the persistence model for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.interactive_learning_portal.backend.testgeneration.converter.LongListJsonConverter;

import jakarta.persistence.Convert;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.math.BigDecimal;

@Entity
@Table(name = "test_answers")
public class TestAttemptQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "attempt_id")
    @JsonIgnore
    private TestAttempt testAttempt;

    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question question;

    @Column(name = "selected_option_id")
    private Long selectedOptionId;

    @Convert(converter = LongListJsonConverter.class)
    @Column(name = "selected_option_ids", columnDefinition = "json")
    private java.util.List<Long> selectedOptionIds;

    @Column(name = "numerical_answer")
    private String numericalAnswer;

    @Column(name = "is_correct")
    private Boolean correct = false;

    @Column(name = "marks_obtained", precision = 5, scale = 2)
    private BigDecimal marksObtained;

    @Column(name = "max_marks", precision = 5, scale = 2)
    private BigDecimal maxMarks;

    @Transient
    private String hint;

    public Long getId() {
        return id;
    }

    public TestAttempt getTestAttempt() {
        return testAttempt;
    }

    public void setTestAttempt(TestAttempt testAttempt) {
        this.testAttempt = testAttempt;
    }

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public Long getSelectedOptionId() {
        return selectedOptionId;
    }

    public void setSelectedOptionId(Long selectedOptionId) {
        this.selectedOptionId = selectedOptionId;
    }

    public java.util.List<Long> getSelectedOptionIds() {
        return selectedOptionIds;
    }

    public void setSelectedOptionIds(java.util.List<Long> selectedOptionIds) {
        this.selectedOptionIds = selectedOptionIds;
    }

    public String getNumericalAnswer() {
        return numericalAnswer;
    }

    public void setNumericalAnswer(String numericalAnswer) {
        this.numericalAnswer = numericalAnswer;
    }

    public boolean isCorrect() {
        return Boolean.TRUE.equals(correct);
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }

    public Integer getMarksObtained() {
        return marksObtained == null ? null : marksObtained.intValue();
    }

    public void setMarksObtained(Integer marksObtained) {
        this.marksObtained = marksObtained == null ? null : BigDecimal.valueOf(marksObtained);
    }

    public Integer getMaxMarks() {
        return maxMarks == null ? null : maxMarks.intValue();
    }

    public void setMaxMarks(Integer maxMarks) {
        this.maxMarks = maxMarks == null ? null : BigDecimal.valueOf(maxMarks);
    }

    public String getHint() {
        return hint;
    }

    public void setHint(String hint) {
        this.hint = hint;
    }
}
