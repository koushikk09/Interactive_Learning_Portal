package com.interactive_learning_portal.backend.testgeneration.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.interactive_learning_portal.backend.testgeneration.entity.Question;
import com.interactive_learning_portal.backend.testgeneration.entity.QuestionOption;
import com.interactive_learning_portal.backend.testgeneration.entity.TestAttempt;
import com.interactive_learning_portal.backend.testgeneration.entity.TestAttemptQuestion;

public class ExamWritingAttemptResponse {

    private Long id;
    private Long testId;
    private Long studentId;
    private Integer attemptNumber;
    private String status;
    private Integer score;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private Integer totalQuestions;
    private Integer durationMinutes;
    private List<ExamWritingAttemptQuestionResponse> testAttemptQuestions;

    public static ExamWritingAttemptResponse from(TestAttempt attempt) {
        ExamWritingAttemptResponse response = new ExamWritingAttemptResponse();
        response.setId(attempt.getId());
        response.setTestId(attempt.getTestId());
        response.setStudentId(attempt.getStudentId());
        response.setAttemptNumber(attempt.getAttemptNumber());
        response.setStatus(attempt.getStatus() == null ? null : attempt.getStatus().name());
        response.setScore(attempt.getScore());
        response.setStartedAt(attempt.getStartedAt());
        response.setCompletedAt(attempt.getCompletedAt());
        response.setTotalQuestions(attempt.getTotalQuestions());
        response.setDurationMinutes(attempt.getDurationMinutes());
        response.setTestAttemptQuestions(
                attempt.getTestAttemptQuestions() == null
                        ? List.of()
                        : attempt.getTestAttemptQuestions().stream()
                                .map(ExamWritingAttemptQuestionResponse::from)
                                .toList()
        );
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTestId() {
        return testId;
    }

    public void setTestId(Long testId) {
        this.testId = testId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Integer getAttemptNumber() {
        return attemptNumber;
    }

    public void setAttemptNumber(Integer attemptNumber) {
        this.attemptNumber = attemptNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public Integer getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(Integer totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public List<ExamWritingAttemptQuestionResponse> getTestAttemptQuestions() {
        return testAttemptQuestions;
    }

    public void setTestAttemptQuestions(List<ExamWritingAttemptQuestionResponse> testAttemptQuestions) {
        this.testAttemptQuestions = testAttemptQuestions;
    }

    public static class ExamWritingAttemptQuestionResponse {
        private Long id;
        private ExamWritingQuestionResponse question;
        private Long selectedOptionId;
        private List<Long> selectedOptionIds;
        private String numericalAnswer;
        private boolean correct;
        private Integer marksObtained;
        private Integer maxMarks;

        public static ExamWritingAttemptQuestionResponse from(TestAttemptQuestion attemptQuestion) {
            ExamWritingAttemptQuestionResponse response = new ExamWritingAttemptQuestionResponse();
            response.setId(attemptQuestion.getId());
            response.setQuestion(ExamWritingQuestionResponse.from(attemptQuestion.getQuestion()));
            response.setSelectedOptionId(attemptQuestion.getSelectedOptionId());
            response.setSelectedOptionIds(attemptQuestion.getSelectedOptionIds());
            response.setNumericalAnswer(attemptQuestion.getNumericalAnswer());
            response.setCorrect(attemptQuestion.isCorrect());
            response.setMarksObtained(attemptQuestion.getMarksObtained());
            response.setMaxMarks(attemptQuestion.getMaxMarks());
            return response;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public ExamWritingQuestionResponse getQuestion() {
            return question;
        }

        public void setQuestion(ExamWritingQuestionResponse question) {
            this.question = question;
        }

        public Long getSelectedOptionId() {
            return selectedOptionId;
        }

        public void setSelectedOptionId(Long selectedOptionId) {
            this.selectedOptionId = selectedOptionId;
        }

        public List<Long> getSelectedOptionIds() {
            return selectedOptionIds;
        }

        public void setSelectedOptionIds(List<Long> selectedOptionIds) {
            this.selectedOptionIds = selectedOptionIds;
        }

        public String getNumericalAnswer() {
            return numericalAnswer;
        }

        public void setNumericalAnswer(String numericalAnswer) {
            this.numericalAnswer = numericalAnswer;
        }

        public boolean isCorrect() {
            return correct;
        }

        public void setCorrect(boolean correct) {
            this.correct = correct;
        }

        public Integer getMarksObtained() {
            return marksObtained;
        }

        public void setMarksObtained(Integer marksObtained) {
            this.marksObtained = marksObtained;
        }

        public Integer getMaxMarks() {
            return maxMarks;
        }

        public void setMaxMarks(Integer maxMarks) {
            this.maxMarks = maxMarks;
        }
    }

    public static class ExamWritingQuestionResponse {
        private Long id;
        private Integer subjectId;
        private String subjectName;
        private String questionText;
        private Integer marks;
        private Double numericalMin;
        private Double numericalMax;
        private String questionType;
        private List<ExamWritingQuestionOptionResponse> options;

        public static ExamWritingQuestionResponse from(Question question) {
            if (question == null) {
                return null;
            }

            ExamWritingQuestionResponse response = new ExamWritingQuestionResponse();
            response.setId(question.getId());
            response.setSubjectId(question.getSubjectId());
            response.setSubjectName(question.getSubjectName());
            response.setQuestionText(question.getQuestionText());
            response.setMarks(question.getMarks());
            response.setNumericalMin(question.getNumericalMin());
            response.setNumericalMax(question.getNumericalMax());
            response.setQuestionType(question.getQuestionType());
            response.setOptions(
                    question.getOptions() == null
                            ? List.of()
                            : question.getOptions().stream()
                                    .map(ExamWritingQuestionOptionResponse::from)
                                    .toList()
            );
            return response;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Integer getSubjectId() {
            return subjectId;
        }

        public void setSubjectId(Integer subjectId) {
            this.subjectId = subjectId;
        }

        public String getSubjectName() {
            return subjectName;
        }

        public void setSubjectName(String subjectName) {
            this.subjectName = subjectName;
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

        public String getQuestionType() {
            return questionType;
        }

        public void setQuestionType(String questionType) {
            this.questionType = questionType;
        }

        public List<ExamWritingQuestionOptionResponse> getOptions() {
            return options;
        }

        public void setOptions(List<ExamWritingQuestionOptionResponse> options) {
            this.options = options;
        }
    }

    public static class ExamWritingQuestionOptionResponse {
        private Long id;
        private String optionText;
        private String optionImageUrl;

        public static ExamWritingQuestionOptionResponse from(QuestionOption option) {
            if (option == null) {
                return null;
            }

            ExamWritingQuestionOptionResponse response = new ExamWritingQuestionOptionResponse();
            response.setId(option.getId());
            response.setOptionText(option.getOptionText());
            response.setOptionImageUrl(option.getOptionImageUrl());
            return response;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getOptionText() {
            return optionText;
        }

        public void setOptionText(String optionText) {
            this.optionText = optionText;
        }

        public String getOptionImageUrl() {
            return optionImageUrl;
        }

        public void setOptionImageUrl(String optionImageUrl) {
            this.optionImageUrl = optionImageUrl;
        }
    }
}
