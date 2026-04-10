/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Handles REST API endpoints for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import com.interactive_learning_portal.backend.testgeneration.dto.SubmitAnswerRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.SubmitTestRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.StudentAttemptSummaryResponse;
import com.interactive_learning_portal.backend.testgeneration.entity.TestAttempt;
import com.interactive_learning_portal.backend.testgeneration.entity.TestAttemptQuestion;
import com.interactive_learning_portal.backend.testgeneration.enums.TestType;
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
    // Purpose: Handles the getAttempt operation for this feature.
    // Inputs: Long attemptId
    // Output: ResponseEntity<TestAttempt>
    public ResponseEntity<?> getAttempt(@PathVariable Long attemptId) {
        TestAttempt attempt = attemptService.getAttemptById(attemptId);
        return ResponseEntity.ok(attemptService.toStudentAttemptResponse(attempt));
    }

    @GetMapping
    // Purpose: Handles the getAttemptHistory operation for this feature.
    // Inputs: CustomUserDetails userDetails
    // Output: ResponseEntity<List<TestAttempt>>
    public ResponseEntity<List<TestAttempt>> getAttemptHistory(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(attemptService.getAttemptHistory(userDetails));
    }

    @GetMapping("/practice")
    // Purpose: Handles the getPracticeAttempts operation for this feature.
    // Inputs: CustomUserDetails userDetails
    // Output: ResponseEntity<List<TestAttempt>>
    public ResponseEntity<List<TestAttempt>> getPracticeAttempts(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(attemptService.getAttemptHistoryByType(userDetails, TestType.PRACTICE));
    }

    @GetMapping("/custom")
    // Purpose: Handles the getCustomAttempts operation for this feature.
    // Inputs: CustomUserDetails userDetails
    // Output: ResponseEntity<List<TestAttempt>>
    public ResponseEntity<List<TestAttempt>> getCustomAttempts(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(attemptService.getAttemptHistoryByType(userDetails, TestType.CUSTOM));
    }

    @GetMapping("/scheduled")
    // Purpose: Handles the getScheduledAttempts operation for this feature.
    // Inputs: CustomUserDetails userDetails
    // Output: ResponseEntity<List<TestAttempt>>
    public ResponseEntity<List<TestAttempt>> getScheduledAttempts(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(attemptService.getAttemptHistoryByType(userDetails, TestType.EXAM));
    }

    @GetMapping("/recent/practice")
    public ResponseEntity<List<StudentAttemptSummaryResponse>> getRecentPracticeAttempts(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(attemptService.getRecentAttemptHistoryByType(userDetails, TestType.PRACTICE, 5));
    }

    @GetMapping("/recent/custom")
    public ResponseEntity<List<StudentAttemptSummaryResponse>> getRecentCustomAttempts(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(attemptService.getRecentAttemptHistoryByType(userDetails, TestType.CUSTOM, 5));
    }

    @GetMapping("/recent/scheduled")
    public ResponseEntity<List<StudentAttemptSummaryResponse>> getRecentScheduledAttempts(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(attemptService.getRecentAttemptHistoryByType(userDetails, TestType.EXAM, 5));
    }

    @PostMapping("/start/{testId}")
    // Purpose: Handles the startTest operation for this feature.
    // Inputs: Long testId, CustomUserDetails userDetails
    // Output: ResponseEntity<TestAttempt>
    public ResponseEntity<?> startTest(
            @PathVariable Long testId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        TestAttempt attempt = attemptService.startTestAttempt(testId, userDetails);
        return ResponseEntity.ok(attemptService.toStudentAttemptResponse(attempt));
    }

    @GetMapping("/{attemptId}/questions")
    // Purpose: Handles the getQuestions operation for this feature.
    // Inputs: Long attemptId
    // Output: ResponseEntity<List<TestAttemptQuestion>>
    public ResponseEntity<List<TestAttemptQuestion>> getQuestions(@PathVariable Long attemptId) {
        return ResponseEntity.ok(attemptService.getQuestionsForAttempt(attemptId));
    }

    @GetMapping({"/question/{attemptQuestionId}/hint", "/questions/{attemptQuestionId}/hint"})
    // Purpose: Handles the getHint operation for this feature.
    // Inputs: Long attemptQuestionId
    // Output: ResponseEntity<String>
    public ResponseEntity<String> getHint(@PathVariable Long attemptQuestionId) {
        return ResponseEntity.ok(attemptService.getHint(attemptQuestionId));
    }

    @GetMapping({
            "/{attemptId}/question/{attemptQuestionId}/hint",
            "/{attemptId}/questions/{attemptQuestionId}/hint"
    })
    // Purpose: Handles the getHintByAttempt operation for this feature.
    // Inputs: Long attemptId, Long attemptQuestionId
    // Output: ResponseEntity<String>
    public ResponseEntity<String> getHintByAttempt(
            @PathVariable Long attemptId,
            @PathVariable Long attemptQuestionId) {
        return ResponseEntity.ok(attemptService.getHint(attemptId, attemptQuestionId));
    }

    @PostMapping("/{attemptId}/answer")
    // Purpose: Handles the submitAnswer operation for this feature.
    // Inputs: Long attemptId, SubmitAnswerRequest request
    // Output: ResponseEntity<TestAttemptQuestion>
    public ResponseEntity<TestAttemptQuestion> submitAnswer(
            @PathVariable Long attemptId,
            @Valid @RequestBody SubmitAnswerRequest request) {

        List<Long> selectedOptionIds = request.getSelectedOptionIds();
        if ((selectedOptionIds == null || selectedOptionIds.isEmpty()) && request.getSelectedOptionId() != null) {
            selectedOptionIds = List.of(request.getSelectedOptionId());
        }

        return ResponseEntity.ok(
                attemptService.submitAnswer(
                        attemptId,
                        request.getAttemptQuestionId(),
                        selectedOptionIds,
                        request.getNumericalAnswer()
                )
        );
    }

    @PostMapping("/{attemptId}/submit")
    // Purpose: Handles the submitTest operation for this feature.
    // Inputs: Long attemptId, SubmitTestRequest request
    // Output: ResponseEntity<TestAttempt>
    public ResponseEntity<TestAttempt> submitTest(
            @PathVariable Long attemptId,
            @RequestBody(required = false) SubmitTestRequest request) {
        return ResponseEntity.ok(attemptService.submitTest(attemptId, request));
    }

}

