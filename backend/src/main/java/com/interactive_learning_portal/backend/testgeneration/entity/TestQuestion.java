package com.interactive_learning_portal.backend.testgeneration.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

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

    // Getters & Setters
    public Long getId() { return id; }

    public Test getTest() { return test; }
    public void setTest(Test test) { this.test = test; }

    public Question getQuestion() { return question; }
    public void setQuestion(Question question) { this.question = question; }
}