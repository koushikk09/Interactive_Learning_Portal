package com.interactive_learning_portal.backend.performanceanalytics.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "student_stats")
public class StudentStats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // FK to STUDENTS
    @Column(name = "student_id", nullable = false)
    private Long studentId;

    // FK to EXAMS — one row per student per exam
    @Column(name = "exam_id", nullable = false)
    private Long examId;

    // Test counts
    @Column(name = "tests_attempted")
    private Integer testsAttempted;

    @Column(name = "tests_available")
    private Integer testsAvailable;

    // Score stats
    @Column(name = "avg_score_percentage")
    private BigDecimal avgScorePercentage;

    @Column(name = "best_score_percentage")
    private BigDecimal bestScorePercentage;

    // Null until student appears in at least one ranked test
    @Column(name = "best_rank")
    private Integer bestRank;

    // Store raw counts — NOT avg of accuracies (that gives wrong number)
    // Accuracy = total_correct / total_attempted_qs at query time
    @Column(name = "total_correct")
    private Integer totalCorrect;

    @Column(name = "total_attempted_qs")
    private Integer totalAttemptedQs;

    // Streak tracking
    @Column(name = "current_streak")
    private Integer currentStreak;

    @Column(name = "max_streak")
    private Integer maxStreak;

    // Used for streak calculation on next login
    @Column(name = "last_attempt_date")
    private LocalDate lastAttemptDate;

    @Column(name = "last_updated_at")
    private LocalDateTime lastUpdatedAt;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
