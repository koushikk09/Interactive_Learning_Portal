/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines the persistence model for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "sme_exam_pattern_sections")
public class SmeExamPatternSection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "pattern_id")
    private SmeExamPattern pattern;

    @Column(name = "subject_id")
    private Long subjectId;

    @Column(name = "section_name")
    private String sectionName;

    @Column(name = "question_type")
    private String questionType;

    @Column(name = "question_count")
    private Integer questionCount;

    @Column(name = "marks_per_question", precision = 5, scale = 2)
    private BigDecimal marksPerQuestion;

    @Column(name = "negative_marks", precision = 5, scale = 2)
    private BigDecimal negativeMarks;

    public Long getId() { return id; }

    public SmeExamPattern getPattern() { return pattern; }
    public void setPattern(SmeExamPattern pattern) { this.pattern = pattern; }

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

    public String getSectionName() { return sectionName; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }

    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }

    public Integer getQuestionCount() { return questionCount; }
    public void setQuestionCount(Integer questionCount) { this.questionCount = questionCount; }

    public Integer getMarksPerQuestion() { return marksPerQuestion == null ? null : marksPerQuestion.intValue(); }
    public void setMarksPerQuestion(Integer marksPerQuestion) { this.marksPerQuestion = marksPerQuestion == null ? null : BigDecimal.valueOf(marksPerQuestion); }

    public Integer getNegativeMarks() { return negativeMarks == null ? null : negativeMarks.intValue(); }
    public void setNegativeMarks(Integer negativeMarks) { this.negativeMarks = negativeMarks == null ? null : BigDecimal.valueOf(negativeMarks); }
}
