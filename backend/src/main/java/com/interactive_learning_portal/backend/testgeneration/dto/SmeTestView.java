/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines request and response payloads for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

public class SmeTestView {
    private Long testId;
    private String testNumber;
    private String testName;
    private String examCode;
    private String status;
    private Integer durationMinutes;
    private String instructions;
    private String patternVersion;
    private SmeTestScheduleView schedule;
    private Long version;
    private List<SmeTestSubjectProgressView> subjects;
    private List<SmeTestQuestionView> questions;

    public Long getTestId() { return testId; }
    public void setTestId(Long testId) { this.testId = testId; }

    public String getTestNumber() { return testNumber; }
    public void setTestNumber(String testNumber) { this.testNumber = testNumber; }

    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }

    public String getExamCode() { return examCode; }
    public void setExamCode(String examCode) { this.examCode = examCode; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public String getPatternVersion() { return patternVersion; }
    public void setPatternVersion(String patternVersion) { this.patternVersion = patternVersion; }

    public SmeTestScheduleView getSchedule() { return schedule; }
    public void setSchedule(SmeTestScheduleView schedule) { this.schedule = schedule; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    public List<SmeTestSubjectProgressView> getSubjects() { return subjects; }
    public void setSubjects(List<SmeTestSubjectProgressView> subjects) { this.subjects = subjects; }

    public List<SmeTestQuestionView> getQuestions() { return questions; }
    public void setQuestions(List<SmeTestQuestionView> questions) { this.questions = questions; }
}
