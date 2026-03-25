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
import java.time.LocalDateTime;

@Entity
@Table(name = "sme_test_questions")
public class SmeTestQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "test_id")
    private SmeTest test;

    @ManyToOne
    @JoinColumn(name = "question_id")
    private Question question;

    @Column(name = "subject_id")
    private Long subjectId;

    @Column(name = "section_name")
    private String sectionName;

    @Column(name = "question_type")
    private String questionType;

    @Column(name = "marks", precision = 5, scale = 2)
    private BigDecimal marks;

    @Column(name = "negative_marks", precision = 5, scale = 2)
    private BigDecimal negativeMarks;

    @Column(name = "display_order")
    private Integer displayOrder;

    @Column(name = "added_by")
    private Long addedBy;

    @Column(name = "added_at")
    private LocalDateTime addedAt;

    public Long getId() { return id; }

    public SmeTest getTest() { return test; }
    public void setTest(SmeTest test) { this.test = test; }

    public Question getQuestion() { return question; }
    public void setQuestion(Question question) { this.question = question; }

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

    public String getSectionName() { return sectionName; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }

    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }

    public Integer getMarks() { return marks == null ? null : marks.intValue(); }
    public void setMarks(Integer marks) { this.marks = marks == null ? null : BigDecimal.valueOf(marks); }

    public Integer getNegativeMarks() { return negativeMarks == null ? null : negativeMarks.intValue(); }
    public void setNegativeMarks(Integer negativeMarks) { this.negativeMarks = negativeMarks == null ? null : BigDecimal.valueOf(negativeMarks); }

    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }

    public Long getAddedBy() { return addedBy; }
    public void setAddedBy(Long addedBy) { this.addedBy = addedBy; }

    public LocalDateTime getAddedAt() { return addedAt; }
    public void setAddedAt(LocalDateTime addedAt) { this.addedAt = addedAt; }
}
