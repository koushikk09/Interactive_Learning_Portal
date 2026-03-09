package com.interactive_learning_portal.backend.testgeneration.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.interactive_learning_portal.backend.testgeneration.dto.SubmitAnswerRequest;
import com.interactive_learning_portal.backend.testgeneration.entity.TestAttempt;
import com.interactive_learning_portal.backend.testgeneration.entity.TestAttemptQuestion;
import com.interactive_learning_portal.backend.testgeneration.entity.Test;
import com.interactive_learning_portal.backend.testgeneration.service.TestGenerationService;
import com.interactive_learning_portal.backend.testgeneration.service.TestAttemptService;

@RestController
@RequestMapping("/api/student/attempts")
public class TestAttemptController {

    private final TestAttemptService attemptService;
    private final TestGenerationService testGenerationService;

    public TestAttemptController(TestAttemptService attemptService, TestGenerationService testGenerationService) {
        this.attemptService = attemptService;
        this.testGenerationService = testGenerationService;
    }

    @GetMapping("/{attemptId}")
    public ResponseEntity<TestAttempt> getAttempt(@PathVariable Long attemptId) {
        return ResponseEntity.ok(attemptService.getAttemptById(attemptId));
    }

    @PostMapping("/start/{testId}")
    public ResponseEntity<TestAttempt> startTest(@PathVariable Long testId) {
        return ResponseEntity.ok(attemptService.startTestAttempt(testId));
    }

    @PostMapping("/start")
    public ResponseEntity<TestAttempt> startTestByNumber(@RequestParam Integer testNumber) {
        Test test = testGenerationService.getTestByNumber(testNumber);
        return ResponseEntity.ok(attemptService.startTestAttempt(test.getId()));
    }

    @GetMapping("/{attemptId}/questions")
    public ResponseEntity<List<TestAttemptQuestion>> getQuestions(@PathVariable Long attemptId) {
        return ResponseEntity.ok(attemptService.getQuestionsForAttempt(attemptId));
    }

    @GetMapping({"/question/{attemptQuestionId}/hint", "/questions/{attemptQuestionId}/hint"})
    public ResponseEntity<String> getHint(@PathVariable Long attemptQuestionId) {
        return ResponseEntity.ok(attemptService.getHint(attemptQuestionId));
    }

    @GetMapping({
            "/{attemptId}/question/{attemptQuestionId}/hint",
            "/{attemptId}/questions/{attemptQuestionId}/hint"
    })
    public ResponseEntity<String> getHintByAttempt(
            @PathVariable Long attemptId,
            @PathVariable Long attemptQuestionId) {
        return ResponseEntity.ok(attemptService.getHint(attemptId, attemptQuestionId));
    }

    @PostMapping("/{attemptId}/answer")
    public ResponseEntity<TestAttemptQuestion> submitAnswer(
            @PathVariable Long attemptId,
            @Valid @RequestBody SubmitAnswerRequest request) {

        return ResponseEntity.ok(
                attemptService.submitAnswer(
                        attemptId,
                        request.getAttemptQuestionId(),
                        request.getSelectedOptionId()
                )
        );
    }

    @PostMapping("/{attemptId}/submit")
    public ResponseEntity<TestAttempt> submitTest(@PathVariable Long attemptId) {
        return ResponseEntity.ok(attemptService.submitTest(attemptId));
    }

}

