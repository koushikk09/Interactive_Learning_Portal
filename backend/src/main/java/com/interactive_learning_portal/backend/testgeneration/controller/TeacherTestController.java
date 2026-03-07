package com.interactive_learning_portal.backend.testgeneration.controller;

import java.util.List;

import com.interactive_learning_portal.backend.testgeneration.dto.AddQuestionsByTextRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.CreateCustomTestRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.CreatePracticeTestRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.TestViewResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.UpdateTestRequest;
import com.interactive_learning_portal.backend.testgeneration.entity.Test;
import com.interactive_learning_portal.backend.testgeneration.service.TestGenerationService;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teacher/tests")
public class TeacherTestController {

    private final TestGenerationService testGenerationService;

    public TeacherTestController(TestGenerationService testGenerationService) {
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
                "TEACHER"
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
                "TEACHER"
        );
        return ResponseEntity.ok(testGenerationService.toTestResponse(test, false));
    }

    @GetMapping
    public ResponseEntity<List<TestViewResponse>> getAllTests() {
        return ResponseEntity.ok(testGenerationService.toTestResponses(testGenerationService.getAllTests(), true));
    }

    @GetMapping("/number/{testNumber}")
    public ResponseEntity<TestViewResponse> getTestByNumber(@PathVariable Integer testNumber) {
        return ResponseEntity.ok(testGenerationService.toTestResponse(testGenerationService.getTestByNumber(testNumber), true));
    }

    @PutMapping("/number/{testNumber}")
    public ResponseEntity<TestViewResponse> updateTestByNumber(@PathVariable Integer testNumber,
                                                               @RequestBody UpdateTestRequest request) {
        Test updated = testGenerationService.updateTestByNumber(
                testNumber,
                request.getTestName(),
                request.getDurationMinutes(),
                request.getStatus()
        );
        return ResponseEntity.ok(testGenerationService.toTestResponse(updated, true));
    }

    @DeleteMapping("/number/{testNumber}")
    public ResponseEntity<Void> deleteTestByNumber(@PathVariable Integer testNumber) {
        testGenerationService.deleteTestByNumber(testNumber);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/number/{testNumber}/questions")
    public ResponseEntity<TestViewResponse> addQuestionsByText(@PathVariable Integer testNumber,
                                                               @RequestBody AddQuestionsByTextRequest request) {
        Test updated = testGenerationService.addQuestionsToTestByNumber(testNumber, request.getQuestionTexts());
        return ResponseEntity.ok(testGenerationService.toTestResponse(updated, true));
    }
}
