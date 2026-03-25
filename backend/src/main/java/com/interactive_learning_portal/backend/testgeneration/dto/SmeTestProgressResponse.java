/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines request and response payloads for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

public class SmeTestProgressResponse {
    private List<SmeTestSubjectProgressView> subjects;

    public List<SmeTestSubjectProgressView> getSubjects() { return subjects; }
    public void setSubjects(List<SmeTestSubjectProgressView> subjects) { this.subjects = subjects; }
}
