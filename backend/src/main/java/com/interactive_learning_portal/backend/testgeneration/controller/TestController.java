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
import com.interactive_learning_portal.backend.testgeneration.service.TestGenerationService;

@RestController
@RequestMapping("/api/student/tests")
public class TestController {

    private final TestGenerationService testGenerationService;

    public TestController(TestGenerationService testGenerationService) {
        this.testGenerationService = testGenerationService;
    }

    @PostMapping("/practice")
    public ResponseEntity<TestViewResponse> createPracticeTest(@Valid @RequestBody CreatePracticeTestRequest request) {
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
                "STUDENT"
        );
        return ResponseEntity.ok(testGenerationService.toTestResponse(test, true));
    }

    @PostMapping("/custom")
    public ResponseEntity<TestViewResponse> createCustomTest(@Valid @RequestBody CreateCustomTestRequest request) {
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
                request.getQuestionTypes(),
                request.getQuestionCount(),
                request.getDurationMinutes(),
                "STUDENT"
        );
        return ResponseEntity.ok(testGenerationService.toTestResponse(test, false));
    }

    @GetMapping
    public ResponseEntity<List<TestViewResponse>> getAllTests() {
        return ResponseEntity.ok(testGenerationService.toTestResponses(testGenerationService.getAllTests(), false));
    }

    @GetMapping("/number/{testNumber}")
    public ResponseEntity<TestViewResponse> getTestByNumber(@PathVariable Integer testNumber) {
        return ResponseEntity.ok(testGenerationService.toTestResponse(testGenerationService.getTestByNumber(testNumber), false));
    }
}
