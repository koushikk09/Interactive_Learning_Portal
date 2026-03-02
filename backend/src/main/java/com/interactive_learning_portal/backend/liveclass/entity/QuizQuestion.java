package com.interactive_learning_portal.backend.liveclass.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "quiz_questions",
        indexes = @Index(name = "idx_questions_quiz_id", columnList = "quiz_id")
)
public class QuizQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "question_id")
    private Long questionId;

    @Column(name = "quiz_id", nullable = false)
    private Long quizId;

    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Column(name = "question_type", length = 30)
    private String questionType;

    @Column(name = "marks", nullable = false)
    private Integer marks;

    @PrePersist
    void onCreate() {
        if (questionType == null || questionType.isBlank()) {
            questionType = "MCQ";
        }
    }

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }

    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }

    public Integer getMarks() { return marks; }
    public void setMarks(Integer marks) { this.marks = marks; }
}


