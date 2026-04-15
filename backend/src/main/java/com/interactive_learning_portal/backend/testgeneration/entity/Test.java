/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines the persistence model for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.interactive_learning_portal.backend.coursemanagement.entity.ExamSubjects;
import com.interactive_learning_portal.backend.testgeneration.enums.Status;
import com.interactive_learning_portal.backend.testgeneration.enums.TestType;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "tests")
public class Test {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_id")
    private Long courseId;

    @Column(name = "exam_id")
    private Long examId;

    @ManyToOne
    @JoinColumn(name = "exam_subject_mapping_id")
    @JsonIgnore
    private ExamSubjects examSubjectMapping;

    @Column(name = "test_type_id")
    private Long testTypeId;

    @Column(name = "title", length = 255)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private Status status;

    @Column(name = "total_questions")
    private Integer totalQuestions;

    @Column(name = "total_marks", precision = 6, scale = 2)
    private BigDecimal totalMarks;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "created_role", length = 50)
    private String createdRole;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Transient
    private Long chapterId;

    @Transient
    private String chapterName;

    @Transient
    private Long subjectId;

    @Transient
    private TestType testType;

    @OneToMany(mappedBy = "test", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<TestQuestion> testQuestions;

    public Long getId() { return id; }

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }

    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }

    public ExamSubjects getExamSubjectMapping() { return examSubjectMapping; }
    public void setExamSubjectMapping(ExamSubjects examSubjectMapping) {
        this.examSubjectMapping = examSubjectMapping;
        if (examSubjectMapping != null
                && examSubjectMapping.getSubject() != null
                && examSubjectMapping.getSubject().getId() != null) {
            this.subjectId = examSubjectMapping.getSubject().getId();
        }
    }

    public Long getSubjectId() {
        if (subjectId != null) {
            return subjectId;
        }
        if (examSubjectMapping == null || examSubjectMapping.getSubject() == null) {
            return null;
        }
        return examSubjectMapping.getSubject().getId();
    }

    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

    public Long getTestTypeId() { return testTypeId; }
    public void setTestTypeId(Long testTypeId) { this.testTypeId = testTypeId; }

    public TestType getTestType() {
        if (testType != null) {
            return testType;
        }
        if (testTypeId == null) {
            return null;
        }
        return switch (testTypeId.intValue()) {
            case 1 -> TestType.PRACTICE;
            case 2 -> TestType.CUSTOM;
            case 3 -> TestType.EXAM;
            default -> null;
        };
    }

    public void setTestType(TestType testType) {
        this.testType = testType;
        if (testType == null) {
            this.testTypeId = null;
            return;
        }
        this.testTypeId = switch (testType) {
            case PRACTICE -> 1L;
            case CUSTOM -> 2L;
            case EXAM -> 3L;
        };
    }

    public String getTestName() { return title; }
    public void setTestName(String testName) { this.title = testName; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Integer getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(Integer totalQuestions) { this.totalQuestions = totalQuestions; }

    public Integer getTotalMarks() { return totalMarks == null ? null : totalMarks.intValue(); }
    public void setTotalMarks(Integer totalMarks) {
        this.totalMarks = totalMarks == null ? null : BigDecimal.valueOf(totalMarks);
    }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }

    public String getCreatedRole() { return createdRole; }
    public void setCreatedRole(String createdRole) { this.createdRole = createdRole; }

    public Long getChapterId() { return chapterId; }
    public void setChapterId(Long chapterId) { this.chapterId = chapterId; }

    public String getChapterName() { return chapterName; }
    public void setChapterName(String chapterName) { this.chapterName = chapterName; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<TestQuestion> getTestQuestions() { return testQuestions; }
    public void setTestQuestions(List<TestQuestion> testQuestions) {
        this.testQuestions = testQuestions;
        if (testQuestions != null) {
            testQuestions.forEach(tq -> tq.setTest(this));
        }
    }
}
