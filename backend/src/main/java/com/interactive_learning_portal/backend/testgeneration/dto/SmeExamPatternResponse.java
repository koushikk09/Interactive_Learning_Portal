/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines request and response payloads for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

import java.math.BigDecimal;
import java.util.List;

public class SmeExamPatternResponse {
    private String examCode;
    private String examName;
    private String version;
    private Integer durationMinutes;
    private List<SubjectPattern> subjects;

    public String getExamCode() { return examCode; }
    public void setExamCode(String examCode) { this.examCode = examCode; }

    public String getExamName() { return examName; }
    public void setExamName(String examName) { this.examName = examName; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public List<SubjectPattern> getSubjects() { return subjects; }
    public void setSubjects(List<SubjectPattern> subjects) { this.subjects = subjects; }

    public static class SubjectPattern {
        private Long subjectId;
        private String subjectName;
        private List<SectionPattern> sections;

        public Long getSubjectId() { return subjectId; }
        public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

        public String getSubjectName() { return subjectName; }
        public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

        public List<SectionPattern> getSections() { return sections; }
        public void setSections(List<SectionPattern> sections) { this.sections = sections; }
    }

    public static class SectionPattern {
        private String sectionName;
        private String questionType;
        private Integer questionCount;
        private Integer marksPerQuestion;
        private BigDecimal negativeMarks;

        public String getSectionName() { return sectionName; }
        public void setSectionName(String sectionName) { this.sectionName = sectionName; }

        public String getQuestionType() { return questionType; }
        public void setQuestionType(String questionType) { this.questionType = questionType; }

        public Integer getQuestionCount() { return questionCount; }
        public void setQuestionCount(Integer questionCount) { this.questionCount = questionCount; }

        public Integer getMarksPerQuestion() { return marksPerQuestion; }
        public void setMarksPerQuestion(Integer marksPerQuestion) { this.marksPerQuestion = marksPerQuestion; }

        public BigDecimal getNegativeMarks() { return negativeMarks; }
        public void setNegativeMarks(BigDecimal negativeMarks) { this.negativeMarks = negativeMarks; }
    }
}
