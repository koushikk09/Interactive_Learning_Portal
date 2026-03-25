/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines request and response payloads for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

public class SmeSuggestSectionResponse {
    private Long subjectId;
    private String subjectName;
    private String sectionName;
    private String questionType;
    private Integer requiredCount;
    private Integer addedCount;
    private Integer suggestedCount;
    private List<Long> questionIds;

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getSectionName() { return sectionName; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }

    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }

    public Integer getRequiredCount() { return requiredCount; }
    public void setRequiredCount(Integer requiredCount) { this.requiredCount = requiredCount; }

    public Integer getAddedCount() { return addedCount; }
    public void setAddedCount(Integer addedCount) { this.addedCount = addedCount; }

    public Integer getSuggestedCount() { return suggestedCount; }
    public void setSuggestedCount(Integer suggestedCount) { this.suggestedCount = suggestedCount; }

    public List<Long> getQuestionIds() { return questionIds; }
    public void setQuestionIds(List<Long> questionIds) { this.questionIds = questionIds; }
}
