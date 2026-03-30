/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines the persistence model for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.entity;

import com.interactive_learning_portal.backend.testgeneration.enums.SmeTestStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sme_tests")
public class SmeTest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exam_id")
    private Long examId;

    @Column(name = "exam_code")
    private String examCode;

    @Column(name = "pattern_version")
    private String patternVersion;

    @Column(name = "test_number")
    private String testNumber;

    @Column(name = "title")
    private String title;

    @Column(name = "instructions", columnDefinition = "TEXT")
    private String instructions;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private SmeTestStatus status;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Column(name = "start_at")
    private LocalDateTime startAt;

    @Column(name = "end_at")
    private LocalDateTime endAt;

    @Column(name = "timezone")
    private String timezone;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Version
    @Column(name = "version")
    private Long version;

    @OneToMany(mappedBy = "test", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<SmeTestQuestion> testQuestions = new ArrayList<>();

    public Long getId() { return id; }

    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }

    public String getExamCode() { return examCode; }
    public void setExamCode(String examCode) { this.examCode = examCode; }

    public String getPatternVersion() { return patternVersion; }
    public void setPatternVersion(String patternVersion) { this.patternVersion = patternVersion; }

    public String getTestNumber() { return testNumber; }
    public void setTestNumber(String testNumber) { this.testNumber = testNumber; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public SmeTestStatus getStatus() { return status; }
    public void setStatus(SmeTestStatus status) { this.status = status; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public LocalDateTime getStartAt() { return startAt; }
    public void setStartAt(LocalDateTime startAt) { this.startAt = startAt; }

    public LocalDateTime getEndAt() { return endAt; }
    public void setEndAt(LocalDateTime endAt) { this.endAt = endAt; }

    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }

    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    public List<SmeTestQuestion> getTestQuestions() { return testQuestions; }
    public void setTestQuestions(List<SmeTestQuestion> testQuestions) {
        clearTestQuestions();
        if (testQuestions != null) {
            testQuestions.forEach(this::addTestQuestion);
        }
    }

    public void addTestQuestion(SmeTestQuestion testQuestion) {
        if (testQuestion == null) {
            return;
        }
        if (testQuestions == null) {
            testQuestions = new ArrayList<>();
        }
        testQuestions.add(testQuestion);
        testQuestion.setTest(this);
    }

    public void removeTestQuestion(SmeTestQuestion testQuestion) {
        if (testQuestion == null || testQuestions == null) {
            return;
        }
        testQuestions.remove(testQuestion);
        testQuestion.setTest(null);
    }

    public void clearTestQuestions() {
        if (testQuestions == null) {
            testQuestions = new ArrayList<>();
            return;
        }
        testQuestions.forEach(testQuestion -> testQuestion.setTest(null));
        testQuestions.clear();
    }
}
