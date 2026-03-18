package com.interactive_learning_portal.backend.testgeneration.controller;

import java.util.List;

import com.interactive_learning_portal.backend.authnotes.repository.TeacherRepository;
import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import com.interactive_learning_portal.backend.testgeneration.dto.AddQuestionsByTextRequest;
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
    public ResponseEntity<TestViewResponse> createPracticeTest(@Valid @RequestBody CreatePracticeTestRequest request) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        Test test = testGenerationService.createPracticeTest(
                request.getTestName(),
                request.getExamCode(),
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
    public ResponseEntity<TestViewResponse> createCustomTest(@Valid @RequestBody CreateCustomTestRequest request) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        Test test = testGenerationService.createCustomTest(
                request.getTestName(),
                request.getExamCode(),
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
    public ResponseEntity<List<TestViewResponse>> getAllTests() {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        return ResponseEntity.ok(
                testGenerationService.toTestResponses(testGenerationService.getAllTests(resolvedTeacherId), true)
        );
    }

    @GetMapping("/number/{testNumber}")
    public ResponseEntity<TestViewResponse> getTestByNumber(@PathVariable Integer testNumber) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        return ResponseEntity.ok(
                testGenerationService.toTestResponse(
                        testGenerationService.getTestByNumber(resolvedTeacherId, testNumber),
                        true
                )
        );
    }

    @PutMapping("/number/{testNumber}")
    public ResponseEntity<TestViewResponse> updateTestByNumber(@PathVariable Integer testNumber,
                                                               @RequestBody UpdateTestRequest request) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        Test updated = testGenerationService.updateTestByNumber(
                resolvedTeacherId,
                testNumber,
                request.getTestName(),
                request.getDurationMinutes(),
                request.getStatus()
        );
        return ResponseEntity.ok(testGenerationService.toTestResponse(updated, true));
    }

    @DeleteMapping("/number/{testNumber}")
    public ResponseEntity<Void> deleteTestByNumber(@PathVariable Integer testNumber) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        testGenerationService.deleteTestByNumber(resolvedTeacherId, testNumber);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/number/{testNumber}/questions")
    public ResponseEntity<TestViewResponse> addQuestionsByText(@PathVariable Integer testNumber,
                                                               @RequestBody AddQuestionsByTextRequest request) {
        Long resolvedTeacherId = resolveTeacherIdOrThrow();
        Test updated = testGenerationService.addQuestionsToTestByNumber(
                resolvedTeacherId,
                testNumber,
                request.getQuestionTexts()
        );
        return ResponseEntity.ok(testGenerationService.toTestResponse(updated, true));
    }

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
