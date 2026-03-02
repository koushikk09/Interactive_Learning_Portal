package com.interactive_learning_portal.backend.testgeneration.entity;

import java.time.LocalDateTime;
import java.util.List;

import com.interactive_learning_portal.backend.testgeneration.enums.Status;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "test_attempts")
public class TestAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long testId;

    @Enumerated(EnumType.STRING)
    private Status status;

    private Integer score;

    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    @OneToMany(mappedBy = "testAttempt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TestAttemptQuestion> testAttemptQuestions;

    // Getters and Setters
    public Long getId() { return id; }

    public Long getTestId() { return testId; }
    public void setTestId(Long testId) { this.testId = testId; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public List<TestAttemptQuestion> getTestAttemptQuestions() { return testAttemptQuestions; }
    public void setTestAttemptQuestions(List<TestAttemptQuestion> testAttemptQuestions) {
        this.testAttemptQuestions = testAttemptQuestions;
    }
}
