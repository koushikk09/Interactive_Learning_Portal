/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Defines request and response payloads for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.dto;

import java.util.List;

public class TestViewResponse {

    private Long testId;
    private String testName;
    private String testType;
    private String status;
    private Integer totalQuestions;
    private Integer totalMarks;
    private Integer durationMinutes;
    private String chapterName;
    private List<QuestionView> questions;

    public Long getTestId() {
        return testId;
    }

    public void setTestId(Long testId) {
        this.testId = testId;
    }

    public String getTestName() {
        return testName;
    }

    public void setTestName(String testName) {
        this.testName = testName;
    }

    public String getTestType() {
        return testType;
    }

    public void setTestType(String testType) {
        this.testType = testType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(Integer totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public Integer getTotalMarks() {
        return totalMarks;
    }

    public void setTotalMarks(Integer totalMarks) {
        this.totalMarks = totalMarks;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getChapterName() {
        return chapterName;
    }

    public void setChapterName(String chapterName) {
        this.chapterName = chapterName;
    }

    public List<QuestionView> getQuestions() {
        return questions;
    }

    public void setQuestions(List<QuestionView> questions) {
        this.questions = questions;
    }

    public static class QuestionView {
        private Long questionId;
        private String questionText;
        private String contentFormat;
        private String difficulty;
        private String questionType;
        private Integer marks;
        private Double numericalMin;
        private Double numericalMax;
        private String hint;
        private List<OptionView> options;

        public Long getQuestionId() {
            return questionId;
        }

        public void setQuestionId(Long questionId) {
            this.questionId = questionId;
        }

        public String getQuestionText() {
            return questionText;
        }

        public void setQuestionText(String questionText) {
            this.questionText = questionText;
        }

        public String getDifficulty() {
            return difficulty;
        }

        public String getContentFormat() {
            return contentFormat;
        }

        public void setContentFormat(String contentFormat) {
            this.contentFormat = contentFormat;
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

        public Integer getMarks() {
            return marks;
        }

        public void setMarks(Integer marks) {
            this.marks = marks;
        }

        public Double getNumericalMin() {
            return numericalMin;
        }

        public void setNumericalMin(Double numericalMin) {
            this.numericalMin = numericalMin;
        }

        public Double getNumericalMax() {
            return numericalMax;
        }

        public void setNumericalMax(Double numericalMax) {
            this.numericalMax = numericalMax;
        }

        public String getHint() {
            return hint;
        }

        public void setHint(String hint) {
            this.hint = hint;
        }

        public List<OptionView> getOptions() {
            return options;
        }

        public void setOptions(List<OptionView> options) {
            this.options = options;
        }

        public static class OptionView {
            private Long optionId;
            private String optionText;

            public Long getOptionId() {
                return optionId;
            }

            public void setOptionId(Long optionId) {
                this.optionId = optionId;
            }

            public String getOptionText() {
                return optionText;
            }

            public void setOptionText(String optionText) {
                this.optionText = optionText;
            }
        }
    }
}
