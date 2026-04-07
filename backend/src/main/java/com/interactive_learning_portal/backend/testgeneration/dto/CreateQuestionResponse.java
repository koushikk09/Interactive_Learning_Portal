/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines request and response payloads for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

public class CreateQuestionResponse {

    private Long questionId;
    private String courseName;
    private String subjectName;
    private String chapterName;
    private String topicName;
    private String questionText;
    private String contentFormat;
    private Integer marks;
    private Double numericalMin;
    private Double numericalMax;
    private String difficulty;
    private String questionType;
    private String hint;
    private String solution;
    private String status;
    private List<QuestionOptionResponse> options;

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getChapterName() {
        return chapterName;
    }

    public void setChapterName(String chapterName) {
        this.chapterName = chapterName;
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public Integer getMarks() {
        return marks;
    }

    public String getContentFormat() {
        return contentFormat;
    }

    public void setContentFormat(String contentFormat) {
        this.contentFormat = contentFormat;
    }

    public void setMarks(Integer marks) {
        this.marks = marks;
    }

    @JsonIgnore
    public Double getNumericalMin() {
        return numericalMin;
    }

    public void setNumericalMin(Double numericalMin) {
        this.numericalMin = numericalMin;
    }

    @JsonIgnore
    public Double getNumericalMax() {
        return numericalMax;
    }

    public void setNumericalMax(Double numericalMax) {
        this.numericalMax = numericalMax;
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

    public String getHint() {
        return hint;
    }

    public void setHint(String hint) {
        this.hint = hint;
    }

    public String getSolution() {
        return solution;
    }

    public void setSolution(String solution) {
        this.solution = solution;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<QuestionOptionResponse> getOptions() {
        return options;
    }

    public void setOptions(List<QuestionOptionResponse> options) {
        this.options = options;
    }
}
