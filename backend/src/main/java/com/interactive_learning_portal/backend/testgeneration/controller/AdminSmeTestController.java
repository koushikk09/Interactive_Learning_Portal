package com.interactive_learning_portal.backend.testgeneration.controller;

import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.testgeneration.dto.*;
import com.interactive_learning_portal.backend.testgeneration.security.AdminAuthGuard;
import com.interactive_learning_portal.backend.testgeneration.service.SmeExamPatternService;
import com.interactive_learning_portal.backend.testgeneration.service.SmeQuestionDiscoveryService;
import com.interactive_learning_portal.backend.testgeneration.service.SmeTestService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/sme")
public class AdminSmeTestController {

    private final AdminAuthGuard adminAuthGuard;
    private final SmeExamPatternService patternService;
    private final SmeQuestionDiscoveryService questionDiscoveryService;
    private final SmeTestService testService;

    public AdminSmeTestController(AdminAuthGuard adminAuthGuard,
                                  SmeExamPatternService patternService,
                                  SmeQuestionDiscoveryService questionDiscoveryService,
                                  SmeTestService testService) {
        this.adminAuthGuard = adminAuthGuard;
        this.patternService = patternService;
        this.questionDiscoveryService = questionDiscoveryService;
        this.testService = testService;
    }

    @GetMapping("/exams")
    public List<SmeExamSummaryDto> listExams(HttpServletRequest request) {
        adminAuthGuard.requireAdmin(request);
        return patternService.listExamSummaries();
    }

    @GetMapping("/exams/{examCode}/pattern")
    public SmeExamPatternResponse getExamPattern(
            HttpServletRequest request,
            @PathVariable String examCode) {
        adminAuthGuard.requireAdmin(request);
        return patternService.getPatternByExamCode(examCode);
    }

    @GetMapping("/questions/search")
    public SmeQuestionSearchResponse searchQuestions(
            HttpServletRequest request,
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
        return questionDiscoveryService.searchQuestions(
                examCode, subjectId, topicId, chapterId, difficulty, questionType, page, size, patternOnly
        );
    }

    @GetMapping("/questions/{questionId}")
    public SmeQuestionPreviewView getQuestionPreview(
            HttpServletRequest request,
            @PathVariable Long questionId) {
        adminAuthGuard.requireAdmin(request);
        return questionDiscoveryService.getQuestionPreview(questionId);
    }

    @PostMapping("/tests")
    public SmeTestView createTest(
            HttpServletRequest request,
            @RequestBody SmeTestCreateRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.createTest(body, admin.getId());
    }

    @PutMapping("/tests/{testId}")
    public SmeTestView updateTest(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestBody SmeTestUpdateRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.updateTest(testId, body, admin.getId());
    }

    @PostMapping("/tests/{testId}/clone")
    public SmeTestView cloneTest(
            HttpServletRequest request,
            @PathVariable Long testId) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.cloneTest(testId, admin.getId());
    }

    @GetMapping("/tests/{testId}")
    public SmeTestView getTest(
            HttpServletRequest request,
            @PathVariable Long testId) {
        adminAuthGuard.requireAdmin(request);
        return testService.getTest(testId);
    }

    @GetMapping("/tests")
    public Page<SmeTestView> listTests(
            HttpServletRequest request,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String examCode,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        adminAuthGuard.requireAdmin(request);
        return testService.listTests(status, examCode, page, size);
    }

    @PostMapping("/tests/{testId}/questions")
    public SmeTestView addQuestions(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestBody SmeTestAddQuestionsRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.addQuestions(testId, body, admin.getId());
    }

    @PutMapping("/tests/{testId}/questions")
    public SmeTestView replaceQuestions(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestBody SmeTestAddQuestionsRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.replaceQuestions(testId, body, admin.getId());
    }

    @DeleteMapping("/tests/{testId}/questions")
    public SmeTestView removeQuestions(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestBody SmeTestRemoveQuestionsRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.removeQuestions(testId, body, admin.getId());
    }

    @PostMapping("/tests/{testId}/questions/reset")
    public SmeTestView resetQuestions(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestParam(required = false) Long version) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.resetQuestions(testId, version, admin.getId());
    }

    @PostMapping("/tests/{testId}/questions/reorder")
    public SmeTestView reorderQuestions(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestBody SmeTestReorderRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.reorderQuestions(testId, body, admin.getId());
    }

    @PostMapping("/tests/{testId}/validate")
    public SmeTestValidateResponse validateTest(
            HttpServletRequest request,
            @PathVariable Long testId) {
        adminAuthGuard.requireAdmin(request);
        return testService.validateTest(testId);
    }

    @PostMapping("/tests/{testId}/validate/section")
    public SmeTestValidateResponse validateSection(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestParam Long subjectId,
            @RequestParam(required = false) String sectionName) {
        adminAuthGuard.requireAdmin(request);
        return testService.validateSection(testId, subjectId, sectionName);
    }

    @PostMapping("/tests/{testId}/publish")
    public SmeTestView publishTest(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestBody SmeTestScheduleRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.publishTest(testId, body, admin.getId());
    }

    @PutMapping("/tests/{testId}/publish")
    public SmeTestView updatePublishSchedule(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestBody SmeTestScheduleRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.updatePublishSchedule(testId, body, admin.getId());
    }

    @PostMapping("/tests/{testId}/unpublish")
    public SmeTestView unpublish(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestParam(required = false) Long version) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.unpublish(testId, version, admin.getId());
    }

    @DeleteMapping("/tests/{testId}")
    public void deleteTest(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestParam(required = false) Long version) {
        User admin = adminAuthGuard.requireAdmin(request);
        testService.softDelete(testId, version, admin.getId());
    }

    @GetMapping("/tests/{testId}/progress")
    public SmeTestProgressResponse getProgress(
            HttpServletRequest request,
            @PathVariable Long testId) {
        adminAuthGuard.requireAdmin(request);
        return testService.getProgress(testId);
    }

    @PostMapping("/tests/{testId}/suggestions")
    public SmeSuggestResponse suggestQuestions(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestBody(required = false) SmeSuggestRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.suggestQuestions(testId, body, admin.getId());
    }

    @GetMapping("/tests/{testId}/logs")
    public List<SmeAuditLogView> getAuditLogs(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        adminAuthGuard.requireAdmin(request);
        return testService.getAuditLogs(testId, page, size);
    }

    @GetMapping("/tests/{testId}/preview")
    public List<SmeQuestionPreviewView> previewTest(
            HttpServletRequest request,
            @PathVariable Long testId) {
        adminAuthGuard.requireAdmin(request);
        return testService.previewTestQuestions(testId);
    }
}
