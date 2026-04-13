/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Handles REST API endpoints for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.interactive_learning_portal.backend.testgeneration.dto.CreateCustomTestRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.CreatePracticeTestRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.TestViewResponse;
import com.interactive_learning_portal.backend.testgeneration.entity.Test;
import com.interactive_learning_portal.backend.testgeneration.entity.TestAttempt;
import com.interactive_learning_portal.backend.testgeneration.service.TestAttemptService;
import com.interactive_learning_portal.backend.testgeneration.service.TestGenerationService;
import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequestMapping("/api/student/tests")
public class TestController {

    private final TestGenerationService testGenerationService;
    private final TestAttemptService testAttemptService;
      
    public TestController(TestGenerationService testGenerationService,
                          TestAttemptService testAttemptService) {
        this.testGenerationService = testGenerationService;
        this.testAttemptService = testAttemptService;
    }

    @PostMapping("/practice")
    // Purpose: Handles the createPracticeTest operation for this feature.
    // Inputs: CreatePracticeTestRequest request
    // Output: ResponseEntity<TestViewResponse>
    public ResponseEntity<TestViewResponse> createPracticeTest(@Valid @RequestBody CreatePracticeTestRequest request) {
        Test test = testGenerationService.createPracticeTest(
                request.getTestName(),
                request.getExamId(),
                request.getSubjectId(),
                request.getSubjectIds(),
                request.getTopicId(),
                request.getTopicIds(),
                request.getChapterId(),
                request.getChapterIds(),
                request.getSubjectName(),
                request.getTopicName(),
                request.getChapterName(),
                request.getDifficulty(),
                request.getDifficulties(),
                request.getQuestionTypes(),
                request.getQuestionCount(),
                "STUDENT"
        );
        return ResponseEntity.ok(testGenerationService.toCreationResponse(test));
    }

    @PostMapping("/custom")
    // Purpose: Handles the createCustomTest operation for this feature.
    // Inputs: CreateCustomTestRequest request
    // Output: ResponseEntity<TestViewResponse>
    public ResponseEntity<TestViewResponse> createCustomTest(@Valid @RequestBody CreateCustomTestRequest request) {
        Test test = testGenerationService.createCustomTest(
                request.getTestName(),
                request.getExamId(),
                request.getSubjectId(),
                request.getSubjectIds(),
                request.getTopicId(),
                request.getTopicIds(),
                request.getChapterId(),
                request.getChapterIds(),
                request.getSubjectName(),
                request.getTopicName(),
                request.getChapterName(),
                request.getDifficulty(),
                request.getDifficulties(),
                "STUDENT"
        );
        return ResponseEntity.ok(testGenerationService.toCreationResponse(test));
    }

    @GetMapping
    // Purpose: Handles the getAllTests operation for this feature.
    // Inputs: None
    // Output: ResponseEntity<List<TestViewResponse>>
    public ResponseEntity<List<TestViewResponse>> getAllTests() {
        return ResponseEntity.ok(testGenerationService.toTestResponses(testGenerationService.getAllTests(), false));
    }

    @GetMapping("/{testId}")
    // Purpose: Handles the getTestById operation for this feature.
    // Inputs: Long testId
    // Output: ResponseEntity<TestViewResponse>
    public ResponseEntity<TestViewResponse> getTestById(@PathVariable Long testId) {
        Test test = testGenerationService.getTestById(testId);
        return ResponseEntity.ok(testGenerationService.toTestResponse(test, false));
    }

    @GetMapping("/{testId}/questions")
    // Purpose: Handles the getTestQuestions operation for this feature.
    // Inputs: Long testId
    // Output: ResponseEntity<List<TestViewResponse.QuestionView>>
    public ResponseEntity<List<TestViewResponse.QuestionView>> getTestQuestions(@PathVariable Long testId) {
        Test test = testGenerationService.getTestById(testId);
        TestViewResponse response = testGenerationService.toTestResponse(test, false);
        return ResponseEntity.ok(response.getQuestions() != null ? response.getQuestions() : List.of());
    }

    @PostMapping("/{testId}/start")
    // Purpose: Handles the startTest operation for this feature.
    // Inputs: Long testId, CustomUserDetails userDetails
    // Output: ResponseEntity<TestAttempt>
    public ResponseEntity<?> startTest(
            @PathVariable Long testId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
       System.out.println("Starting test with ID: " + testId + " for user: " + (userDetails != null ? userDetails.getUsername() : "anonymous"));
        try {
            TestAttempt attempt = testAttemptService.startTestAttempt(testId, userDetails);
            return ResponseEntity.ok(testAttemptService.toStudentAttemptResponse(attempt));
        } catch (Exception e) {
            System.err.println("Error starting test attempt: " + e.getMessage());
            e.printStackTrace();
            throw e; // Re-throw to let Spring handle the response
        }
    }
}
