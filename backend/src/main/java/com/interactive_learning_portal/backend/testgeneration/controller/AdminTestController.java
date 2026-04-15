/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Admin test management controller for dropdowns, filters and test operations
 */

package com.interactive_learning_portal.backend.testgeneration.controller;

import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.coursemanagement.dto.ExamResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.SubjectResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.service.ExamService;
import com.interactive_learning_portal.backend.coursemanagement.service.SubjectService;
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
@RequestMapping("/api/admin/tests")
public class AdminTestController {

    private final AdminAuthGuard adminAuthGuard;
    private final ExamService examService;
    private final SubjectService subjectService;
    private final SmeExamPatternService patternService;
    private final SmeQuestionDiscoveryService questionDiscoveryService;
    private final SmeTestService testService;

    public AdminTestController(AdminAuthGuard adminAuthGuard,
                              ExamService examService,
                              SubjectService subjectService,
                              SmeExamPatternService patternService,
                              SmeQuestionDiscoveryService questionDiscoveryService,
                              SmeTestService testService) {
        this.adminAuthGuard = adminAuthGuard;
        this.examService = examService;
        this.subjectService = subjectService;
        this.patternService = patternService;
        this.questionDiscoveryService = questionDiscoveryService;
        this.testService = testService;
    }

    @GetMapping("/exams")
    public List<ExamResponseDTO> getAllExams(HttpServletRequest request) {
        adminAuthGuard.requireAdmin(request);
        return examService.getAllExams();
    }

    @GetMapping("/exams/{examId}/subjects")
    public List<SubjectResponseDTO> getSubjectsByExam(HttpServletRequest request, @PathVariable Long examId) {
        adminAuthGuard.requireAdmin(request);
        return subjectService.getSubjectsByExam(examId);
    }

    @GetMapping("/filters/exam-codes")
    public List<SmeExamSummaryDto> getExamCodes(HttpServletRequest request) {
        adminAuthGuard.requireAdmin(request);
        return patternService.listExamSummaries();
    }

    @GetMapping("/filters/statuses")
    public List<String> getTestStatuses(HttpServletRequest request) {
        adminAuthGuard.requireAdmin(request);
        return List.of("DRAFT", "SCHEDULED", "PUBLISHED", "ARCHIVED");
    }

    @GetMapping("/filters/difficulties")
    public List<String> getDifficulties(HttpServletRequest request) {
        adminAuthGuard.requireAdmin(request);
        return List.of("EASY", "MEDIUM", "HARD");
    }

    @GetMapping("/filters/question-types")
    public List<String> getQuestionTypes(HttpServletRequest request) {
        adminAuthGuard.requireAdmin(request);
        return List.of("MCQ", "MULTIPLE_SELECT", "TRUE_FALSE", "SHORT_ANSWER", "LONG_ANSWER");
    }

    @PostMapping("/create")
    public SmeTestView createTest(HttpServletRequest request, @RequestBody SmeTestCreateRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.createTest(body, admin.getId());
    }

    @PostMapping("/{testId}/schedule")
    public SmeTestView scheduleTest(HttpServletRequest request, 
                                   @PathVariable Long testId, 
                                   @RequestBody SmeTestScheduleRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.publishTest(testId, body, admin.getId());
    }

    @PostMapping("/{testId}/validate")
    public SmeTestValidateResponse validateTest(HttpServletRequest request, @PathVariable Long testId) {
        adminAuthGuard.requireAdmin(request);
        return testService.validateTest(testId);
    }

    @GetMapping("/{testId}")
    public SmeTestView getTest(HttpServletRequest request, @PathVariable Long testId) {
        adminAuthGuard.requireAdmin(request);
        return testService.getTest(testId);
    }

    @GetMapping
    public Page<SmeTestView> listTests(HttpServletRequest request,
                                       @RequestParam(required = false) String status,
                                       @RequestParam(required = false) String examCode,
                                       @RequestParam(required = false) Integer page,
                                       @RequestParam(required = false) Integer size) {
        adminAuthGuard.requireAdmin(request);
        return testService.listTests(status, examCode, page, size);
    }

    @PutMapping("/{testId}")
    public SmeTestView updateTest(HttpServletRequest request, 
                                  @PathVariable Long testId, 
                                  @RequestBody SmeTestUpdateRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.updateTest(testId, body, admin.getId());
    }

    @DeleteMapping("/{testId}")
    public void deleteTest(HttpServletRequest request, 
                          @PathVariable Long testId,
                          @RequestParam(required = false) Long version) {
        User admin = adminAuthGuard.requireAdmin(request);
        testService.softDelete(testId, version, admin.getId());
    }

    @PostMapping("/{testId}/questions")
    public SmeTestView addQuestions(HttpServletRequest request, 
                                    @PathVariable Long testId,
                                    @RequestBody SmeTestAddQuestionsRequest body) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.addQuestions(testId, body, admin.getId());
    }

    @GetMapping("/questions/search")
    public SmeQuestionSearchResponse searchQuestions(HttpServletRequest request,
                                                     @RequestParam(required = false) String examCode,
                                                     @RequestParam(required = false) Long subjectId,
                                                     @RequestParam(required = false) Long topicId,
                                                     @RequestParam(required = false) Long chapterId,
                                                     @RequestParam(required = false) String difficulty,
                                                     @RequestParam(required = false) String questionType,
                                                     @RequestParam(required = false) Integer page,
                                                     @RequestParam(required = false) Integer size) {
        adminAuthGuard.requireAdmin(request);
        return questionDiscoveryService.searchQuestions(
                examCode, subjectId, topicId, chapterId, difficulty, questionType, page, size, true
        );
    }

    @GetMapping("/{testId}/progress")
    public SmeTestProgressResponse getTestProgress(HttpServletRequest request, @PathVariable Long testId) {
        adminAuthGuard.requireAdmin(request);
        return testService.getProgress(testId);
    }

    @PostMapping("/{testId}/clone")
    public SmeTestView cloneTest(HttpServletRequest request, @PathVariable Long testId) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.cloneTest(testId, admin.getId());
    }

    @PostMapping("/{testId}/unpublish")
    public SmeTestView unpublishTest(HttpServletRequest request, 
                                     @PathVariable Long testId,
                                     @RequestParam(required = false) Long version) {
        User admin = adminAuthGuard.requireAdmin(request);
        return testService.unpublish(testId, version, admin.getId());
    }
}
