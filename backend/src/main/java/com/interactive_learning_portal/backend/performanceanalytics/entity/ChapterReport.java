package com.interactive_learning_portal.backend.performanceanalytics.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "chapter_reports")
public class ChapterReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // FK to TEST_ATTEMPTS
    @Column(name = "attempt_id", nullable = false)
    private Long attemptId;

    // Denormalized for faster queries
    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "test_id", nullable = false)
    private Long testId;

    // Denormalized from QUESTIONS — needed for teacher subject filter
    @Column(name = "subject_id", nullable = false)
    private Long subjectId;

    @Column(name = "chapter_id", nullable = false)
    private Long chapterId;

    @Column(name = "topic_id", nullable = false)
    private Long topicId;

    @Column(name = "total")
    private Integer total;

    @Column(name = "correct")
    private Integer correct;

    @Column(name = "incorrect")
    private Integer incorrect;

    @Column(name = "skipped")
    private Integer skipped;

    @Column(name = "marks_obtained")
    private BigDecimal marksObtained;

    @Column(name = "avg_time_seconds")
    private BigDecimal avgTimeSeconds;

    // Difficulty split — needed for chapter drilldown
    @Column(name = "easy_correct")
    private Integer easyCorrect;

    @Column(name = "easy_total")
    private Integer easyTotal;

    @Column(name = "medium_correct")
    private Integer mediumCorrect;

    @Column(name = "medium_total")
    private Integer mediumTotal;

    @Column(name = "hard_correct")
    private Integer hardCorrect;

    @Column(name = "hard_total")
    private Integer hardTotal;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}