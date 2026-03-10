package com.interactive_learning_portal.backend.performanceanalytics.entity;
// Author : Sanjay Patendla
// Description : DB table mapped to Java object

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data                    // generates all getters, setters, toString, equals, hashCode
@NoArgsConstructor       // generates empty constructor — required by JPA
@AllArgsConstructor      // generates constructor with all fields
@Entity
@Table(name = "test_reports")
public class TestReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Foreign key to TEST_ATTEMPTS — raw Long, no @ManyToOne
    @Column(name = "attempt_id", nullable = false, unique = true)
    private Long attemptId;

    // Foreign key to STUDENTS
    @Column(name = "student_id", nullable = false)
    private Long studentId;

    // Foreign key to TESTS
    @Column(name = "test_id", nullable = false)
    private Long testId;

    // Score fields — DECIMAL in DB → BigDecimal in Java
    @Column(name = "total_score")
    private BigDecimal totalScore;

    @Column(name = "max_score")
    private BigDecimal maxScore;

    @Column(name = "percentage")
    private BigDecimal percentage;

    // Question count fields
    @Column(name = "correct_count")
    private Integer correctCount;

    @Column(name = "incorrect_count")
    private Integer incorrectCount;

    @Column(name = "skipped_count")
    private Integer skippedCount;

    // Marks breakdown — for negative marking exams (JEE, NEET, BITSAT)
    @Column(name = "marks_gained")
    private BigDecimal marksGained;

    @Column(name = "marks_lost")
    private BigDecimal marksLost;

    @Column(name = "time_taken_seconds")
    private Integer timeTakenSeconds;

    // NULL until rank computation job runs after test window closes
    @Column(name = "rank_position")
    private Integer rankPosition;

    @Column(name = "total_students")
    private Integer totalStudents;

    @Column(name = "percentile")
    private BigDecimal percentile;

    // updatable = false → JPA never tries to overwrite created_at on update
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
