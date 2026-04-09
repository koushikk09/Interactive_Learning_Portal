/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines the persistence model for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.entity;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.List;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.interactive_learning_portal.backend.coursemanagement.entity.ExamSubjects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_id")
    private Integer courseId;

    @Column(name = "exam_id")
    private Integer examId;

    @Column(name = "created_by")
    private Long createdBy;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "exam_subject_mapping_id")
    @JsonIgnore
    private ExamSubjects examSubjectMapping;

    @Transient
    private Integer subjectId;

    @Column(name = "chapter_id")
    private Integer chapterId;

    @Column(name = "topic_id")
    @NotNull(message = "topicId is required")
    private Integer topicId;

    @Column(name = "question_text", nullable = false, columnDefinition = "LONGTEXT")
    @NotBlank(message = "questionText is required")
    private String questionText;

    @NotNull(message = "marks is required")
    @DecimalMin(value = "1.0", inclusive = true, message = "marks must be at least 1")
    @Column(name = "marks", precision = 5, scale = 2)
    private BigDecimal marks;

    @Column(name = "numerical_min", precision = 10, scale = 4)
    private BigDecimal numericalMin;

    @Column(name = "numerical_max", precision = 10, scale = 4)
    private BigDecimal numericalMax;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "hint")
    private String hint;

    @Column(name = "difficulty")
    private String difficulty;

    @Column(name = "question_type")
    private String questionType;

    @Transient
    private String status;

    @Transient
    private String subjectName;

    @Transient
    private String topicName;

    @Transient
    private String chapterName;

    @Transient
    private String courseName;

    @Transient
    private String examName;

    @Transient
    private String contentFormat;

    @Valid
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    private List<QuestionOption> options;

    public Long getId() {
        return id;
    }

    public Integer getCourseId() {
        return courseId;
    }

    public void setCourseId(Integer courseId) {
        this.courseId = courseId;
    }

    public Integer getExamId() {
        return examId;
    }

    public void setExamId(Integer examId) {
        this.examId = examId;
    }

    public Integer getSubjectId() {
        if (subjectId != null) {
            return subjectId;
        }
        if (examSubjectMapping == null || examSubjectMapping.getSubject() == null) {
            return null;
        }
        Long id = examSubjectMapping.getSubject().getId();
        return id == null ? null : Math.toIntExact(id);
    }

    public void setSubjectId(Integer subjectId) {
        this.subjectId = subjectId;
    }

    public ExamSubjects getExamSubjectMapping() {
        return examSubjectMapping;
    }

    public void setExamSubjectMapping(ExamSubjects examSubjectMapping) {
        this.examSubjectMapping = examSubjectMapping;
        if (examSubjectMapping != null && examSubjectMapping.getSubject() != null
                && examSubjectMapping.getSubject().getId() != null) {
            this.subjectId = Math.toIntExact(examSubjectMapping.getSubject().getId());
        }
    }

    public Integer getChapterId() {
        return chapterId;
    }

    public void setChapterId(Integer chapterId) {
        this.chapterId = chapterId;
    }

    public Integer getTopicId() {
        return topicId;
    }

    public void setTopicId(Integer topicId) {
        this.topicId = topicId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public Integer getMarks() {
        return marks == null ? null : marks.intValue();
    }

    public void setMarks(Integer marks) {
        this.marks = marks == null ? null : BigDecimal.valueOf(marks);
    }

    public Double getNumericalMin() {
        return numericalMin == null ? null : numericalMin.doubleValue();
    }

    public void setNumericalMin(Double numericalMin) {
        this.numericalMin = numericalMin == null ? null : BigDecimal.valueOf(numericalMin);
    }

    public Double getNumericalMax() {
        return numericalMax == null ? null : numericalMax.doubleValue();
    }

    public void setNumericalMax(Double numericalMax) {
        this.numericalMax = numericalMax == null ? null : BigDecimal.valueOf(numericalMax);
    }

    public String getHint() {
        return hint;
    }

    public void setHint(String hint) {
        this.hint = hint;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getQuestionType() {
        return questionType;
    }

    public void setQuestionType(String questionType) {
        this.questionType = questionType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }

    public String getChapterName() {
        return chapterName;
    }

    public void setChapterName(String chapterName) {
        this.chapterName = chapterName;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getExamName() {
        return examName;
    }

    public void setExamName(String examName) {
        this.examName = examName;
    }

    public String getContentFormat() {
        return contentFormat;
    }

    public void setContentFormat(String contentFormat) {
        this.contentFormat = contentFormat;
    }

    public List<QuestionOption> getOptions() {
        return options;
    }

    public void setOptions(List<QuestionOption> options) {
        this.options = options;
    }

    @JsonIgnore
    public Long getCorrectOptionId() {
        if (options == null) {
            return null;
        }

        return options.stream()
                .filter(Objects::nonNull)
                .filter(QuestionOption::isCorrect)
                .map(QuestionOption::getId)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

    @JsonIgnore
    public List<Long> getCorrectOptionIds() {
        if (options == null) {
            return List.of();
        }
        return options.stream()
                .filter(Objects::nonNull)
                .filter(QuestionOption::isCorrect)
                .map(QuestionOption::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @JsonProperty("correctAnswerText")
    public String getCorrectAnswerText() {
        if (options == null) {
            return null;
        }

        List<String> correctAnswers = options.stream()
                .filter(Objects::nonNull)
                .filter(QuestionOption::isCorrect)
                .map(QuestionOption::getOptionText)
                .filter(text -> text != null && !text.isBlank())
                .collect(Collectors.toList());

        if (correctAnswers.isEmpty()) {
            return null;
        }

        return String.join(", ", correctAnswers);
    }
}
