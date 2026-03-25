/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines request and response payloads for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

public class SmeSuggestRequest {
    private List<String> difficulties;
    private List<String> questionTypes;
    private List<Long> subjectIds;
    private List<Long> topicIds;
    private List<Long> chapterIds;
    private Integer maxPerSection;
    private boolean apply;

    public List<String> getDifficulties() { return difficulties; }
    public void setDifficulties(List<String> difficulties) { this.difficulties = difficulties; }

    public List<String> getQuestionTypes() { return questionTypes; }
    public void setQuestionTypes(List<String> questionTypes) { this.questionTypes = questionTypes; }

    public List<Long> getSubjectIds() { return subjectIds; }
    public void setSubjectIds(List<Long> subjectIds) { this.subjectIds = subjectIds; }

    public List<Long> getTopicIds() { return topicIds; }
    public void setTopicIds(List<Long> topicIds) { this.topicIds = topicIds; }

    public List<Long> getChapterIds() { return chapterIds; }
    public void setChapterIds(List<Long> chapterIds) { this.chapterIds = chapterIds; }

    public Integer getMaxPerSection() { return maxPerSection; }
    public void setMaxPerSection(Integer maxPerSection) { this.maxPerSection = maxPerSection; }

    public boolean isApply() { return apply; }
    public void setApply(boolean apply) { this.apply = apply; }
}
