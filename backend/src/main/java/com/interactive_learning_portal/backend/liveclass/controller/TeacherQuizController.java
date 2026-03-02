package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.request.AddQuestionRequest;
import com.interactive_learning_portal.backend.liveclass.dto.request.CreateQuizRequest;
import com.interactive_learning_portal.backend.liveclass.dto.response.QuestionResponse;
import com.interactive_learning_portal.backend.liveclass.entity.Quiz;
import com.interactive_learning_portal.backend.liveclass.entity.QuizQuestion;
import com.interactive_learning_portal.backend.liveclass.service.QuizService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/teacher/quizzes")
public class TeacherQuizController {

    private final QuizService quizService;

    public TeacherQuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    /**
     * Create quiz
     */
    @PostMapping
    public ResponseEntity<Quiz> createQuiz(
            @Valid @RequestBody CreateQuizRequest request
    ) {
        Quiz quiz = quizService.createQuiz(
                request.getClassId(),
                request.getTeacherId(),
                request
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(quiz);
    }

    /**
     * Add question WITH ALL OPTIONS in one request
     */
    @PostMapping("/{quizId}/questions")
    public ResponseEntity<QuizQuestion> addQuestion(
            @PathVariable Long quizId,
            @Valid @RequestBody AddQuestionRequest request
    ) {
        QuizQuestion question = quizService.addQuestion(quizId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(question);
    }

    @GetMapping("/{quizId}/questions")
    public ResponseEntity<List<QuestionResponse>> getQuestionsForTeacher(
            @PathVariable Long quizId
    ) {
        return ResponseEntity.ok(quizService.getQuizQuestionsForTeacher(quizId));
    }

    @PutMapping("/{quizId}/live-class-ended")
    public ResponseEntity<String> markLiveClassEnded(
            @PathVariable Long quizId
    ) {
        quizService.markLiveClassEnded(quizId);
        return ResponseEntity.ok("Live class marked as ended for this quiz");
    }

    /**
     * Activate quiz
     */
    @PutMapping("/{quizId}/activate")
    public ResponseEntity<String> activateQuiz(
            @PathVariable Long quizId
    ) {
        quizService.activateQuiz(quizId);
        return ResponseEntity.ok("Quiz activated successfully");
    }
}


