/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines request and response payloads for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

public class SmeTestSubjectProgressView {
    private Long subjectId;
    private String subjectName;
    private List<SmeTestSectionProgressView> sections;

    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public List<SmeTestSectionProgressView> getSections() { return sections; }
    public void setSections(List<SmeTestSectionProgressView> sections) { this.sections = sections; }
}
