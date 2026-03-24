/**
 * Author: B Tejaswini
 * Description: JPA entity mapping for liveclass data.
 */

package com.interactive_learning_portal.backend.liveclass.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.interactive_learning_portal.backend.authnotes.entity.Student;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "quiz_attempts",
        uniqueConstraints = @UniqueConstraint(name = "uk_attempt_quiz_student", columnNames = {"quiz_id", "student_id"})
)
// Feature: Liveclass module component
public class QuizAttempt {

// Section: Fields and dependencies

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "score")
    private Integer score = 0;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "started_at", nullable = false, updatable = false)
    private LocalDateTime startedAt;

    @PrePersist
    void onCreate() {
        if (score == null) {
            score = 0;
        }
        if (startedAt == null) {
            startedAt = LocalDateTime.now();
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
    public Long getAttemptId() {
        return id;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long attemptId
 * Output: void
 */
    public void setAttemptId(Long attemptId) {
        this.id = attemptId;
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
 * Output: Student
 */
    public Student getStudent() {
        return student;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Student student
 * Output: void
 */
    public void setStudent(Student student) {
        this.student = student;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Long
 */
    public Long getStudentId() {
        return student != null ? student.getId() : null;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Long studentId
 * Output: void
 */
    public void setStudentId(Long studentId) {
        if (studentId == null) {
            this.student = null;
            return;
        }
        if (this.student == null) {
            this.student = new Student();
        }
        this.student.setId(studentId);
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: Integer
 */
    public Integer getScore() {
        return score;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: Integer score
 * Output: void
 */
    public void setScore(Integer score) {
        this.score = score;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: LocalDateTime
 */
    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: LocalDateTime submittedAt
 * Output: void
 */
    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

/**
 * Purpose: Gets the requested value.
 * Inputs: None
 * Output: LocalDateTime
 */
    public LocalDateTime getStartedAt() {
        return startedAt;
    }

/**
 * Purpose: Sets the provided value.
 * Inputs: LocalDateTime startedAt
 * Output: void
 */
    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

}
