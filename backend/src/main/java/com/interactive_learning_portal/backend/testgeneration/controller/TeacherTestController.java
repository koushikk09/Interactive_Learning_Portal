/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Handles REST API endpoints for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.controller;

import java.util.List;

import com.interactive_learning_portal.backend.authnotes.repository.TeacherRepository;
import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import com.interactive_learning_portal.backend.testgeneration.dto.AddQuestionsByIdRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.CreateCustomTestRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.CreatePracticeTestRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.TestViewResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.UpdateTestRequest;
import com.interactive_learning_portal.backend.testgeneration.entity.Test;
import com.interactive_learning_portal.backend.testgeneration.service.TestGenerationService;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/teacher/tests")
public class TeacherTestController {

    private final TestGenerationService testGenerationService;
    private final TeacherRepository teacherRepository;

    public TeacherTestController(TestGenerationService testGenerationService,
                                 TeacherRepository teacherRepository) {
        this.testGenerationService = testGenerationService;
        this.teacherRepository = teacherRepository;
    }

    @PostMapping("/practice")
    // Purpose: Handles the createPracticeTest operation for this feature.
    // Inputs: CreatePracticeTestRequest request
    // Output: ResponseEntity<TestViewResponse>
    public ResponseEntity<TestViewResponse> createPracticeTest(@Valid @RequestBody CreatePracticeTestRequest request) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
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
                "TEACHER",
                resolvedTeacherId
        );
        return ResponseEntity.ok(testGenerationService.toTestResponse(test, true));
    }

    @PostMapping("/custom")
    // Purpose: Handles the createCustomTest operation for this feature.
    // Inputs: CreateCustomTestRequest request
    // Output: ResponseEntity<TestViewResponse>
    public ResponseEntity<TestViewResponse> createCustomTest(@Valid @RequestBody CreateCustomTestRequest request) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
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
                "TEACHER",
                resolvedTeacherId
        );
        return ResponseEntity.ok(testGenerationService.toTestResponse(test, false));
    }

    @GetMapping
    // Purpose: Handles the getAllTests operation for this feature.
    // Inputs: None
    // Output: ResponseEntity<List<TestViewResponse>>
    public ResponseEntity<List<TestViewResponse>> getAllTests() {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        return ResponseEntity.ok(
                testGenerationService.toTestResponses(testGenerationService.getAllTests(resolvedTeacherId), true)
        );
    }

    @GetMapping("/{testId}")
    // Purpose: Handles the getTestById operation for this feature.
    // Inputs: Long testId
    // Output: ResponseEntity<TestViewResponse>
    public ResponseEntity<TestViewResponse> getTestById(@PathVariable Long testId) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        return ResponseEntity.ok(
                testGenerationService.toTestResponse(
                        testGenerationService.getTestByIdAndCreator(resolvedTeacherId, testId),
                        true
                )
        );
    }

    @PutMapping("/{testId}")
    // Purpose: Handles the updateTestById operation for this feature.
    // Inputs: Long testId, UpdateTestRequest request
    // Output: ResponseEntity<TestViewResponse>
    public ResponseEntity<TestViewResponse> updateTestById(@PathVariable Long testId,
                                                               @RequestBody UpdateTestRequest request) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        Test updated = testGenerationService.updateTestById(
                resolvedTeacherId,
                testId,
                request.getTestName(),
                request.getDurationMinutes(),
                request.getStatus()
        );
        return ResponseEntity.ok(testGenerationService.toTestResponse(updated, true));
    }

    @DeleteMapping("/{testId}")
    // Purpose: Handles the deleteTestById operation for this feature.
    // Inputs: Long testId
    // Output: ResponseEntity<Void>
    public ResponseEntity<Void> deleteTestById(@PathVariable Long testId) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        testGenerationService.deleteTestById(resolvedTeacherId, testId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{testId}/questions")
    // Purpose: Handles the addQuestionsById operation for this feature.
    // Inputs: Long testId, AddQuestionsByIdRequest request
    // Output: ResponseEntity<TestViewResponse>
    public ResponseEntity<TestViewResponse> addQuestionsById(@PathVariable Long testId,
                                                             @RequestBody AddQuestionsByIdRequest request) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        Test updated = testGenerationService.addQuestionsToTestById(
                resolvedTeacherId,
                testId,
                request.getQuestionIds()
        );
        return ResponseEntity.ok(testGenerationService.toTestResponse(updated, true));
    }

    // Purpose: Handles the resolveTeacherIdOrThrow operation for this feature.
    // Inputs: None
    // Output: Long
    private Long resolveTeacherIdOrThrow() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        Long userId = null;
        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUserDetails userDetails) {
            userId = userDetails.getId();
        }
        String email = authentication.getName();
        if (userId == null && (email != null && !email.isBlank())) {
            userId = teacherRepository.findUserIdByEmail(email).orElse(null);
        }
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unable to resolve user from JWT");
        }
        return teacherRepository.findUserIdByUserId(userId).orElse(userId);
    }
}
