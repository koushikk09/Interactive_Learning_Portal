package com.interactive_learning_portal.backend.performanceanalytics.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.interactive_learning_portal.backend.coursemanagement.entity.ExamSubjects;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "subject_reports")
public class SubjectReport {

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

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "subject_id")
    private ExamSubjects examSubjectMapping;

    @Transient
    private Long subjectId;

    // NONE = single type exam (NEET, KCET)
    // MCQ/NUMERICAL/MULTI_SELECT = multi-section exam (JEE, Manipal)
    @Column(name = "question_type", nullable = false)
    private String questionType;

    @Column(name = "total_questions")
    private Integer totalQuestions;

    @Column(name = "correct")
    private Integer correct;

    @Column(name = "incorrect")
    private Integer incorrect;

    @Column(name = "skipped")
    private Integer skipped;

    @Column(name = "marks_obtained")
    private BigDecimal marksObtained;

    @Column(name = "max_marks")
    private BigDecimal maxMarks;

    @Column(name = "marks_lost")
    private BigDecimal marksLost;

    // Difficulty split — needed for subject drilldown dashboard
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

    @Column(name = "avg_time_seconds")
    private BigDecimal avgTimeSeconds;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public Long getSubjectId() {
        if (subjectId != null) {
            return subjectId;
        }
        if (examSubjectMapping == null || examSubjectMapping.getSubject() == null) {
            return null;
        }
        return examSubjectMapping.getSubject().getId();
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public ExamSubjects getExamSubjectMapping() {
        return examSubjectMapping;
    }

    public void setExamSubjectMapping(ExamSubjects examSubjectMapping) {
        this.examSubjectMapping = examSubjectMapping;
        if (examSubjectMapping != null && examSubjectMapping.getSubject() != null) {
            this.subjectId = examSubjectMapping.getSubject().getId();
        }
    }
}
