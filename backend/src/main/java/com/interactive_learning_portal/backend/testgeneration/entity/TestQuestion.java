/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines the persistence model for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "test_questions")
public class TestQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "test_id")
    @JsonBackReference
    private Test test;

    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question question;

    @Column(name = "marks", precision = 5, scale = 2)
    private BigDecimal marks;

    @Column(name = "negative_marks", precision = 5, scale = 2)
    private BigDecimal negativeMarks;

    @Column(name = "display_order")
    private Integer displayOrder;

    // Getters & Setters
    public Long getId() { return id; }

    public Test getTest() { return test; }
    public void setTest(Test test) { this.test = test; }

    public Question getQuestion() { return question; }
    public void setQuestion(Question question) { this.question = question; }

    public Integer getMarks() { return marks == null ? null : marks.intValue(); }
    public void setMarks(Integer marks) {
        this.marks = marks == null ? null : BigDecimal.valueOf(marks);
    }

    public Integer getNegativeMarks() { return negativeMarks == null ? null : negativeMarks.intValue(); }
    public void setNegativeMarks(Integer negativeMarks) {
        this.negativeMarks = negativeMarks == null ? null : BigDecimal.valueOf(negativeMarks);
    }

    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
}
