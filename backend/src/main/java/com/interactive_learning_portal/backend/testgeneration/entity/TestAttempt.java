/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines the persistence model for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.interactive_learning_portal.backend.testgeneration.enums.Status;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "test_attempts")
public class TestAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "test_id")
    private Long testId;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "attempt_number")
    private Integer attemptNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private Status status;

    @Column(name = "score", precision = 6, scale = 2)
    private BigDecimal score;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "total_questions")
    private Integer totalQuestions;

    @Transient
    private Integer durationMinutes;

    @OneToMany(mappedBy = "testAttempt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TestAttemptQuestion> testAttemptQuestions;

    public Long getId() { return id; }

    public Long getTestId() { return testId; }
    public void setTestId(Long testId) { this.testId = testId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Integer getAttemptNumber() { return attemptNumber; }
    public void setAttemptNumber(Integer attemptNumber) { this.attemptNumber = attemptNumber; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Integer getScore() { return score == null ? null : score.intValue(); }
    public void setScore(Integer score) {
        this.score = score == null ? null : BigDecimal.valueOf(score);
    }

    public LocalDateTime getStartedAt() { return startTime; }
    public void setStartedAt(LocalDateTime startedAt) { this.startTime = startedAt; }

    public LocalDateTime getCompletedAt() { return endTime; }
    public void setCompletedAt(LocalDateTime completedAt) { this.endTime = completedAt; }

    public Integer getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(Integer totalQuestions) { this.totalQuestions = totalQuestions; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public List<TestAttemptQuestion> getTestAttemptQuestions() { return testAttemptQuestions; }
    public void setTestAttemptQuestions(List<TestAttemptQuestion> testAttemptQuestions) {
        this.testAttemptQuestions = testAttemptQuestions;
    }
}
