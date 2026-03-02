package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

import com.interactive_learning_portal.backend.testgeneration.enums.Difficulty;
import com.interactive_learning_portal.backend.testgeneration.enums.QuestionType;

public class CreateQuestionRequest {

    private Long subjectId;
    private Long topicId;

    private String questionText;
    private QuestionType questionType;
    private Difficulty difficulty;

    private Integer marks;
    private String hint;

    private List<QuestionOptionRequest> options;

    // ---------- Getters & Setters ----------

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public Long getTopicId() {
        return topicId;
    }

    public void setTopicId(Long topicId) {
        this.topicId = topicId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public QuestionType getQuestionType() {
        return questionType;
    }

    public void setQuestionType(QuestionType questionType) {
        this.questionType = questionType;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public Integer getMarks() {
        return marks;
    }

    public void setMarks(Integer marks) {
        this.marks = marks;
    }

    public String getHint() {
        return hint;
    }

    public void setHint(String hint) {
        this.hint = hint;
    }

    public List<QuestionOptionRequest> getOptions() {
        return options;
    }

    public void setOptions(List<QuestionOptionRequest> options) {
        this.options = options;
    }
}