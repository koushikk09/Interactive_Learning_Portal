/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Handles REST API endpoints for the test generation module.
 */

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
    // Purpose: Handles the listExams operation for this feature.
    // Inputs: HttpServletRequest request
    // Output: List<SmeExamSummaryDto>
    public List<SmeExamSummaryDto> listExams(HttpServletRequest request) {
        adminAuthGuard.requireAdmin(request);
        return patternService.listExamSummaries();
    }

    @GetMapping("/exams/{examCode}/pattern")
    // Purpose: Handles the getExamPattern operation for this feature.
    // Inputs: HttpServletRequest request, String examCode
    // Output: SmeExamPatternResponse
    public SmeExamPatternResponse getExamPattern(
            HttpServletRequest request,
            @PathVariable String examCode) {
        adminAuthGuard.requireAdmin(request);
        return patternService.getPatternByExamCode(examCode);
    }

    @PostMapping("/exams/{examCode}/pattern")
    // Purpose: Handles the saveExamPattern operation for this feature.
    // Inputs: HttpServletRequest request, String examCode, SmeExamPatternUpsertRequest body
    // Output: SmeExamPatternResponse
    public SmeExamPatternResponse saveExamPattern(
            HttpServletRequest request,
            @PathVariable String examCode,
            @RequestBody SmeExamPatternUpsertRequest body) {
        adminAuthGuard.requireAdmin(request);
        return patternService.savePattern(examCode, body);
    }

    @PutMapping("/exams/{examCode}/pattern")
    // Purpose: Handles the updateExamPattern operation for this feature.
    // Inputs: HttpServletRequest request, String examCode, SmeExamPatternUpsertRequest body
    // Output: SmeExamPatternResponse
    public SmeExamPatternResponse updateExamPattern(
            HttpServletRequest request,
            @PathVariable String examCode,
            @RequestBody SmeExamPatternUpsertRequest body) {
        adminAuthGuard.requireAdmin(request);
        return patternService.savePattern(examCode, body);
    }

    @GetMapping("/questions/search")
    // Purpose: Handles the searchQuestions operation for this feature.
    // Inputs: HttpServletRequest request, String examCode, Long subjectId, Long topicId, Long chapterId, String difficulty, String questionType, Integer page, Integer size, boolean patternOnly
    // Output: SmeQuestionSearchResponse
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
    // Purpose: Handles the getQuestionPreview operation for this feature.
    // Inputs: HttpServletRequest request, Long questionId
    // Output: SmeQuestionPreviewView
    public SmeQuestionPreviewView getQuestionPreview(
            HttpServletRequest request,
            @PathVariable Long questionId) {
        adminAuthGuard.requireAdmin(request);
        return questionDiscoveryService.getQuestionPreview(questionId);
    }

    @PostMapping("/tests")
    // Purpose: Handles the createTest operation for this feature.
    // Inputs: HttpServletRequest request, SmeTestCreateRequest body
    // Output: SmeTestView
    public SmeTestView createTest(
            HttpServletRequest request,
            @RequestBody SmeTestCreateRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.createTest(body, admin.getId());
    }

    @PutMapping("/tests/{testId}")
    // Purpose: Handles the updateTest operation for this feature.
    // Inputs: HttpServletRequest request, Long testId, SmeTestUpdateRequest body
    // Output: SmeTestView
    public SmeTestView updateTest(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestBody SmeTestUpdateRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.updateTest(testId, body, admin.getId());
    }

    @PostMapping("/tests/{testId}/clone")
    // Purpose: Handles the cloneTest operation for this feature.
    // Inputs: HttpServletRequest request, Long testId
    // Output: SmeTestView
    public SmeTestView cloneTest(
            HttpServletRequest request,
            @PathVariable Long testId) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.cloneTest(testId, admin.getId());
    }

    @GetMapping("/tests/{testId}")
    // Purpose: Handles the getTest operation for this feature.
    // Inputs: HttpServletRequest request, Long testId
    // Output: SmeTestView
    public SmeTestView getTest(
            HttpServletRequest request,
            @PathVariable Long testId) {
        adminAuthGuard.requireAdmin(request);
        return testService.getTest(testId);
    }

    @GetMapping("/tests")
    // Purpose: Handles the listTests operation for this feature.
    // Inputs: HttpServletRequest request, String status, String examCode, Integer page, Integer size
    // Output: Page<SmeTestView>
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
    // Purpose: Handles the addQuestions operation for this feature.
    // Inputs: HttpServletRequest request, Long testId, SmeTestAddQuestionsRequest body
    // Output: SmeTestView
    public SmeTestView addQuestions(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestBody SmeTestAddQuestionsRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.addQuestions(testId, body, admin.getId());
    }

    @PutMapping("/tests/{testId}/questions")
    // Purpose: Handles the replaceQuestions operation for this feature.
    // Inputs: HttpServletRequest request, Long testId, SmeTestAddQuestionsRequest body
    // Output: SmeTestView
    public SmeTestView replaceQuestions(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestBody SmeTestAddQuestionsRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.replaceQuestions(testId, body, admin.getId());
    }

    @DeleteMapping("/tests/{testId}/questions")
    // Purpose: Handles the removeQuestions operation for this feature.
    // Inputs: HttpServletRequest request, Long testId, SmeTestRemoveQuestionsRequest body
    // Output: SmeTestView
    public SmeTestView removeQuestions(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestBody SmeTestRemoveQuestionsRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.removeQuestions(testId, body, admin.getId());
    }

    @PostMapping("/tests/{testId}/questions/reset")
    // Purpose: Handles the resetQuestions operation for this feature.
    // Inputs: HttpServletRequest request, Long testId, Long version
    // Output: SmeTestView
    public SmeTestView resetQuestions(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestParam(required = false) Long version) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.resetQuestions(testId, version, admin.getId());
    }

    @PostMapping("/tests/{testId}/questions/reorder")
    // Purpose: Handles the reorderQuestions operation for this feature.
    // Inputs: HttpServletRequest request, Long testId, SmeTestReorderRequest body
    // Output: SmeTestView
    public SmeTestView reorderQuestions(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestBody SmeTestReorderRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.reorderQuestions(testId, body, admin.getId());
    }

    @PostMapping("/tests/{testId}/validate")
    // Purpose: Handles the validateTest operation for this feature.
    // Inputs: HttpServletRequest request, Long testId
    // Output: SmeTestValidateResponse
    public SmeTestValidateResponse validateTest(
            HttpServletRequest request,
            @PathVariable Long testId) {
        adminAuthGuard.requireAdmin(request);
        return testService.validateTest(testId);
    }

    @PostMapping("/tests/{testId}/validate/section")
    // Purpose: Handles the validateSection operation for this feature.
    // Inputs: HttpServletRequest request, Long testId, Long subjectId, String sectionName
    // Output: SmeTestValidateResponse
    public SmeTestValidateResponse validateSection(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestParam Long subjectId,
            @RequestParam(required = false) String sectionName) {
        adminAuthGuard.requireAdmin(request);
        return testService.validateSection(testId, subjectId, sectionName);
    }

    @PostMapping("/tests/{testId}/publish")
    // Purpose: Handles the publishTest operation for this feature.
    // Inputs: HttpServletRequest request, Long testId, SmeTestScheduleRequest body
    // Output: SmeTestView
    public SmeTestView publishTest(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestBody SmeTestScheduleRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.publishTest(testId, body, admin.getId());
    }

    @PutMapping("/tests/{testId}/publish")
    // Purpose: Handles the updatePublishSchedule operation for this feature.
    // Inputs: HttpServletRequest request, Long testId, SmeTestScheduleRequest body
    // Output: SmeTestView
    public SmeTestView updatePublishSchedule(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestBody SmeTestScheduleRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.updatePublishSchedule(testId, body, admin.getId());
    }

    @PostMapping("/tests/{testId}/unpublish")
    // Purpose: Handles the unpublish operation for this feature.
    // Inputs: HttpServletRequest request, Long testId, Long version
    // Output: SmeTestView
    public SmeTestView unpublish(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestParam(required = false) Long version) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.unpublish(testId, version, admin.getId());
    }

    @DeleteMapping("/tests/{testId}")
    // Purpose: Handles the deleteTest operation for this feature.
    // Inputs: HttpServletRequest request, Long testId, Long version
    // Output: void
    public void deleteTest(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestParam(required = false) Long version) {
        User admin = adminAuthGuard.requireAdmin(request);
        testService.softDelete(testId, version, admin.getId());
    }

    @GetMapping("/tests/{testId}/progress")
    // Purpose: Handles the getProgress operation for this feature.
    // Inputs: HttpServletRequest request, Long testId
    // Output: SmeTestProgressResponse
    public SmeTestProgressResponse getProgress(
            HttpServletRequest request,
            @PathVariable Long testId) {
        adminAuthGuard.requireAdmin(request);
        return testService.getProgress(testId);
    }

    @PostMapping("/tests/{testId}/suggestions")
    // Purpose: Handles the suggestQuestions operation for this feature.
    // Inputs: HttpServletRequest request, Long testId, SmeSuggestRequest body
    // Output: SmeSuggestResponse
    public SmeSuggestResponse suggestQuestions(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestBody(required = false) SmeSuggestRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.suggestQuestions(testId, body, admin.getId());
    }

    @GetMapping("/tests/{testId}/logs")
    // Purpose: Handles the getAuditLogs operation for this feature.
    // Inputs: HttpServletRequest request, Long testId, Integer page, Integer size
    // Output: List<SmeAuditLogView>
    public List<SmeAuditLogView> getAuditLogs(
            HttpServletRequest request,
            @PathVariable Long testId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        adminAuthGuard.requireAdmin(request);
        return testService.getAuditLogs(testId, page, size);
    }

    @GetMapping("/tests/{testId}/preview")
    // Purpose: Handles the previewTest operation for this feature.
    // Inputs: HttpServletRequest request, Long testId
    // Output: List<SmeQuestionPreviewView>
    public List<SmeQuestionPreviewView> previewTest(
            HttpServletRequest request,
            @PathVariable Long testId) {
        adminAuthGuard.requireAdmin(request);
        return testService.previewTestQuestions(testId);
    }
}
