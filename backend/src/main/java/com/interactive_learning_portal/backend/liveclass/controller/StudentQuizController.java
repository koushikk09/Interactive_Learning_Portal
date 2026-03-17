package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.response.QuestionResponse;
import com.interactive_learning_portal.backend.liveclass.dto.response.QuizResponse;
import com.interactive_learning_portal.backend.liveclass.dto.request.SubmitQuizRequest;
import com.interactive_learning_portal.backend.liveclass.dto.response.QuizResultResponse;
import com.interactive_learning_portal.backend.liveclass.entity.QuizAttempt;
import com.interactive_learning_portal.backend.liveclass.security.StudentAuthGuard;
import com.interactive_learning_portal.backend.liveclass.service.QuizService;
import com.interactive_learning_portal.backend.liveclass.service.QuizAttemptService;
import jakarta.validation.constraints.Positive;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import java.util.List;

@RestController
@Validated
@RequestMapping("/api/student/quizzes")
public class StudentQuizController {

    private final QuizAttemptService quizAttemptService;
    private final QuizService quizService;
    private final StudentAuthGuard studentAuthGuard;

    public StudentQuizController(
            QuizAttemptService quizAttemptService,
            QuizService quizService,
            StudentAuthGuard studentAuthGuard
    ) {
        this.quizAttemptService = quizAttemptService;
        this.quizService = quizService;
        this.studentAuthGuard = studentAuthGuard;
    }

    @GetMapping
    public ResponseEntity<List<QuizResponse>> getActiveQuizzesByClass(
            @RequestParam @Positive Long classId,
            HttpServletRequest httpRequest
    ) {
        studentAuthGuard.requireStudent(httpRequest);
        return ResponseEntity.ok(quizService.getActiveQuizzesByClass(classId));
    }

    @GetMapping("/{quizId}/questions")
    public ResponseEntity<List<QuestionResponse>> getQuestionsForQuiz(
            @PathVariable Long quizId,
            HttpServletRequest httpRequest
    ) {
        studentAuthGuard.requireStudent(httpRequest);
        return ResponseEntity.ok(quizService.getQuizQuestionsForStudent(quizId));
    }

    /**
     * Start quiz attempt
     */
    @PostMapping("/{quizId}/start")
    public ResponseEntity<QuizAttempt> startQuiz(
            @PathVariable Long quizId,
            @RequestParam @Positive Long studentId,
            HttpServletRequest httpRequest
    ) {
        studentAuthGuard.requireStudent(httpRequest);
        QuizAttempt attempt = quizAttemptService.startQuiz(quizId, studentId);
        return new ResponseEntity<>(attempt, HttpStatus.CREATED);
    }

    /**
     * Submit quiz answers
     */
    @PostMapping("/{attemptId}/submit")
    public ResponseEntity<QuizResultResponse> submitQuiz(
            @PathVariable Long attemptId,
            @Valid @RequestBody SubmitQuizRequest request,
            HttpServletRequest httpRequest
    ) {
        studentAuthGuard.requireStudent(httpRequest);
        QuizResultResponse result =
                quizAttemptService.submitQuiz(attemptId, request);
        return ResponseEntity.ok(result);
    }
}


