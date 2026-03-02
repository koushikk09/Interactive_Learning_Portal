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
import com.interactive_learning_portal.backend.testgeneration.entity.Test;
import com.interactive_learning_portal.backend.testgeneration.service.TestGenerationService;

@RestController
@RequestMapping({"/api/student/tests", "/api/tests"})
public class TestController {

    private final TestGenerationService testGenerationService;

    public TestController(TestGenerationService testGenerationService) {
        this.testGenerationService = testGenerationService;
    }

    @PostMapping("/practice")
    public ResponseEntity<Test> createPracticeTest(@Valid @RequestBody CreatePracticeTestRequest request) {
        Test test = testGenerationService.createPracticeTest(
                request.getTestName(),
                request.getSubjectId(),
                request.getTopicId(),
                request.getChapterId(),
                request.getQuestionCount()
        );
        return ResponseEntity.ok(test);
    }

    @PostMapping("/custom")
    public ResponseEntity<Test> createCustomTest(@Valid @RequestBody CreateCustomTestRequest request) {
        Test test = testGenerationService.createCustomTest(
                request.getTestName(),
                request.getSubjectId(),
                request.getTopicId(),
                request.getChapterId(),
                request.getDifficulty(),
                request.getQuestionCount(),
                request.getDurationMinutes()
        );
        return ResponseEntity.ok(test);
    }

    @GetMapping
    public ResponseEntity<List<Test>> getAllTests() {
        return ResponseEntity.ok(testGenerationService.getAllTests());
    }

    @GetMapping("/{testId}")
    public ResponseEntity<Test> getTestById(@PathVariable Long testId) {
        return ResponseEntity.ok(testGenerationService.getTestById(testId));
    }
}
