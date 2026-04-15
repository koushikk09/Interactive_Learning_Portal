/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Comprehensive admin test management controller with all CRUD operations
 */

package com.interactive_learning_portal.backend.testgeneration.controller;

import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.testgeneration.dto.*;
import com.interactive_learning_portal.backend.testgeneration.security.AdminAuthGuard;
import com.interactive_learning_portal.backend.testgeneration.service.SmeTestService;
import com.interactive_learning_portal.backend.testgeneration.service.SmeExamPatternService;
import com.interactive_learning_portal.backend.testgeneration.service.SmeQuestionDiscoveryService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/test-management")
public class AdminTestManagementController {

    private final AdminAuthGuard adminAuthGuard;
    private final SmeTestService testService;
    private final SmeExamPatternService patternService;
    private final SmeQuestionDiscoveryService questionDiscoveryService;

    public AdminTestManagementController(AdminAuthGuard adminAuthGuard,
                                        SmeTestService testService,
                                        SmeExamPatternService patternService,
                                        SmeQuestionDiscoveryService questionDiscoveryService) {
        this.adminAuthGuard = adminAuthGuard;
        this.testService = testService;
        this.patternService = patternService;
        this.questionDiscoveryService = questionDiscoveryService;
    }

    // Test Creation and Management
    @PostMapping("/tests")
    public ResponseEntity<SmeTestView> createTest(HttpServletRequest request, @RequestBody SmeTestCreateRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        SmeTestView test = testService.createTest(body, admin.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(test);
    }

    @GetMapping("/tests/{testId}")
    public ResponseEntity<SmeTestView> getTest(HttpServletRequest request, @PathVariable Long testId) {
        adminAuthGuard.requireAdmin(request);
        SmeTestView test = testService.getTest(testId);
        return ResponseEntity.ok(test);
    }

    @PutMapping("/tests/{testId}")
    public ResponseEntity<SmeTestView> updateTest(HttpServletRequest request, 
                                                 @PathVariable Long testId, 
                                                 @RequestBody SmeTestUpdateRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        SmeTestView test = testService.updateTest(testId, body, admin.getId());
        return ResponseEntity.ok(test);
    }

    @DeleteMapping("/tests/{testId}")
    public ResponseEntity<Void> deleteTest(HttpServletRequest request, 
                                           @PathVariable Long testId,
                                           @RequestParam(required = false) Long version) {
        User admin = adminAuthGuard.requireAdmin(request);
        testService.softDelete(testId, version, admin.getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tests")
    public ResponseEntity<Page<SmeTestView>> listTests(HttpServletRequest request,
                                                      @RequestParam(required = false) String status,
                                                      @RequestParam(required = false) String examCode,
                                                      @RequestParam(required = false) Integer page,
                                                      @RequestParam(required = false) Integer size) {
        adminAuthGuard.requireAdmin(request);
        Page<SmeTestView> tests = testService.listTests(status, examCode, page, size);
        return ResponseEntity.ok(tests);
    }

    // Test Scheduling
    @PostMapping("/tests/{testId}/schedule")
    public ResponseEntity<SmeTestView> scheduleTest(HttpServletRequest request, 
                                                   @PathVariable Long testId, 
                                                   @RequestBody SmeTestScheduleRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        SmeTestView test = testService.publishTest(testId, body, admin.getId());
        return ResponseEntity.ok(test);
    }

    @PutMapping("/tests/{testId}/schedule")
    public ResponseEntity<SmeTestView> updateSchedule(HttpServletRequest request, 
                                                     @PathVariable Long testId, 
                                                     @RequestBody SmeTestScheduleRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        SmeTestView test = testService.updatePublishSchedule(testId, body, admin.getId());
        return ResponseEntity.ok(test);
    }

    @PostMapping("/tests/{testId}/unpublish")
    public ResponseEntity<SmeTestView> unpublishTest(HttpServletRequest request, 
                                                     @PathVariable Long testId,
                                                     @RequestParam(required = false) Long version) {
        User admin = adminAuthGuard.requireAdmin(request);
        SmeTestView test = testService.unpublish(testId, version, admin.getId());
        return ResponseEntity.ok(test);
    }

    // Test Validation
    @PostMapping("/tests/{testId}/validate")
    public ResponseEntity<SmeTestValidateResponse> validateTest(HttpServletRequest request, @PathVariable Long testId) {
        adminAuthGuard.requireAdmin(request);
        SmeTestValidateResponse validation = testService.validateTest(testId);
        return ResponseEntity.ok(validation);
    }

    @PostMapping("/tests/{testId}/validate/section")
    public ResponseEntity<SmeTestValidateResponse> validateSection(HttpServletRequest request, 
                                                                  @PathVariable Long testId,
                                                                  @RequestParam Long subjectId,
                                                                  @RequestParam(required = false) String sectionName) {
        adminAuthGuard.requireAdmin(request);
        SmeTestValidateResponse validation = testService.validateSection(testId, subjectId, sectionName);
        return ResponseEntity.ok(validation);
    }

    // Question Management
    @PostMapping("/tests/{testId}/questions")
    public ResponseEntity<SmeTestView> addQuestions(HttpServletRequest request, 
                                                    @PathVariable Long testId,
                                                    @RequestBody SmeTestAddQuestionsRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        SmeTestView test = testService.addQuestions(testId, body, admin.getId());
        return ResponseEntity.ok(test);
    }

    @PutMapping("/tests/{testId}/questions")
    public ResponseEntity<SmeTestView> replaceQuestions(HttpServletRequest request, 
                                                         @PathVariable Long testId,
                                                         @RequestBody SmeTestAddQuestionsRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        SmeTestView test = testService.replaceQuestions(testId, body, admin.getId());
        return ResponseEntity.ok(test);
    }

    @DeleteMapping("/tests/{testId}/questions")
    public ResponseEntity<SmeTestView> removeQuestions(HttpServletRequest request, 
                                                         @PathVariable Long testId,
                                                         @RequestBody SmeTestRemoveQuestionsRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        SmeTestView test = testService.removeQuestions(testId, body, admin.getId());
        return ResponseEntity.ok(test);
    }

    @PostMapping("/tests/{testId}/questions/reset")
    public ResponseEntity<SmeTestView> resetQuestions(HttpServletRequest request, 
                                                      @PathVariable Long testId,
                                                      @RequestParam(required = false) Long version) {
        User admin = adminAuthGuard.requireAdmin(request);
        SmeTestView test = testService.resetQuestions(testId, version, admin.getId());
        return ResponseEntity.ok(test);
    }

    @PostMapping("/tests/{testId}/questions/reorder")
    public ResponseEntity<SmeTestView> reorderQuestions(HttpServletRequest request, 
                                                         @PathVariable Long testId,
                                                         @RequestBody SmeTestReorderRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        SmeTestView test = testService.reorderQuestions(testId, body, admin.getId());
        return ResponseEntity.ok(test);
    }

    // Question Discovery and Search
    @GetMapping("/questions/search")
    public ResponseEntity<SmeQuestionSearchResponse> searchQuestions(HttpServletRequest request,
                                                                     @RequestParam(required = false) String examCode,
                                                                     @RequestParam(required = false) Long subjectId,
                                                                     @RequestParam(required = false) Long topicId,
                                                                     @RequestParam(required = false) Long chapterId,
                                                                     @RequestParam(required = false) String difficulty,
                                                                     @RequestParam(required = false) String questionType,
                                                                     @RequestParam(required = false) Integer page,
                                                                     @RequestParam(required = false) Integer size,
                                                                     @RequestParam(required = false, defaultValue = "true") boolean patternOnly) {
        adminAuthGuard.requireAdmin(request);
        SmeQuestionSearchResponse response = questionDiscoveryService.searchQuestions(
                examCode, subjectId, topicId, chapterId, difficulty, questionType, page, size, patternOnly
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/questions/{questionId}/preview")
    public ResponseEntity<SmeQuestionPreviewView> getQuestionPreview(HttpServletRequest request, 
                                                                    @PathVariable Long questionId) {
        adminAuthGuard.requireAdmin(request);
        SmeQuestionPreviewView preview = questionDiscoveryService.getQuestionPreview(questionId);
        return ResponseEntity.ok(preview);
    }

    // Test Progress and Analytics
    @GetMapping("/tests/{testId}/progress")
    public ResponseEntity<SmeTestProgressResponse> getTestProgress(HttpServletRequest request, @PathVariable Long testId) {
        adminAuthGuard.requireAdmin(request);
        SmeTestProgressResponse progress = testService.getProgress(testId);
        return ResponseEntity.ok(progress);
    }

    @GetMapping("/tests/{testId}/preview")
    public ResponseEntity<List<SmeQuestionPreviewView>> previewTest(HttpServletRequest request, @PathVariable Long testId) {
        adminAuthGuard.requireAdmin(request);
        List<SmeQuestionPreviewView> preview = testService.previewTestQuestions(testId);
        return ResponseEntity.ok(preview);
    }

    // Test Utilities
    @PostMapping("/tests/{testId}/clone")
    public ResponseEntity<SmeTestView> cloneTest(HttpServletRequest request, @PathVariable Long testId) {
        User admin = adminAuthGuard.requireAdmin(request);
        SmeTestView test = testService.cloneTest(testId, admin.getId());
        return ResponseEntity.ok(test);
    }

    @PostMapping("/tests/{testId}/suggestions")
    public ResponseEntity<SmeSuggestResponse> suggestQuestions(HttpServletRequest request, 
                                                               @PathVariable Long testId,
                                                               @RequestBody(required = false) SmeSuggestRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        SmeSuggestResponse suggestions = testService.suggestQuestions(testId, body, admin.getId());
        return ResponseEntity.ok(suggestions);
    }

    @GetMapping("/tests/{testId}/logs")
    public ResponseEntity<List<SmeAuditLogView>> getAuditLogs(HttpServletRequest request, 
                                                             @PathVariable Long testId,
                                                             @RequestParam(required = false) Integer page,
                                                             @RequestParam(required = false) Integer size) {
        adminAuthGuard.requireAdmin(request);
        List<SmeAuditLogView> logs = testService.getAuditLogs(testId, page, size);
        return ResponseEntity.ok(logs);
    }

    // Pattern Management
    @GetMapping("/patterns")
    public ResponseEntity<List<SmeExamSummaryDto>> getExamPatterns(HttpServletRequest request) {
        adminAuthGuard.requireAdmin(request);
        List<SmeExamSummaryDto> patterns = patternService.listExamSummaries();
        return ResponseEntity.ok(patterns);
    }

    @GetMapping("/patterns/{examCode}")
    public ResponseEntity<SmeExamPatternResponse> getExamPattern(HttpServletRequest request, @PathVariable String examCode) {
        adminAuthGuard.requireAdmin(request);
        SmeExamPatternResponse pattern = patternService.getPatternByExamCode(examCode);
        return ResponseEntity.ok(pattern);
    }

    @PostMapping("/patterns/{examCode}")
    public ResponseEntity<SmeExamPatternResponse> saveExamPattern(HttpServletRequest request, 
                                                                  @PathVariable String examCode,
                                                                  @RequestBody SmeExamPatternUpsertRequest body) {
        adminAuthGuard.requireAdmin(request);
        SmeExamPatternResponse pattern = patternService.savePattern(examCode, body);
        return ResponseEntity.ok(pattern);
    }

    @PutMapping("/patterns/{examCode}")
    public ResponseEntity<SmeExamPatternResponse> updateExamPattern(HttpServletRequest request, 
                                                                    @PathVariable String examCode,
                                                                    @RequestBody SmeExamPatternUpsertRequest body) {
        adminAuthGuard.requireAdmin(request);
        SmeExamPatternResponse pattern = patternService.savePattern(examCode, body);
        return ResponseEntity.ok(pattern);
    }
}
