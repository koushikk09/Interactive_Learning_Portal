/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Handles teacher REST API endpoints for scheduled test generation.
 */

package com.interactive_learning_portal.backend.testgeneration.controller;

import com.interactive_learning_portal.backend.authnotes.entity.Teacher;
import com.interactive_learning_portal.backend.authnotes.repository.TeacherRepository;
import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.testgeneration.dto.*;
import com.interactive_learning_portal.backend.testgeneration.entity.Question;
import com.interactive_learning_portal.backend.testgeneration.entity.SmeTest;
import com.interactive_learning_portal.backend.testgeneration.enums.SmeTestStatus;
import com.interactive_learning_portal.backend.testgeneration.repository.QuestionRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.SmeTestRepository;
import com.interactive_learning_portal.backend.testgeneration.service.SmeExamPatternService;
import com.interactive_learning_portal.backend.testgeneration.service.SmeQuestionDiscoveryService;
import com.interactive_learning_portal.backend.testgeneration.service.SmeTestService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/teacher/sme")
public class TeacherSmeTestController {

    private final TeacherRepository teacherRepository;
    private final SmeTestRepository testRepository;
    private final QuestionRepository questionRepository;
    private final SmeExamPatternService patternService;
    private final SmeQuestionDiscoveryService questionDiscoveryService;
    private final SmeTestService testService;
    private final JdbcTemplate jdbcTemplate;

    public TeacherSmeTestController(TeacherRepository teacherRepository,
                                    SmeTestRepository testRepository,
                                    QuestionRepository questionRepository,
                                    SmeExamPatternService patternService,
                                    SmeQuestionDiscoveryService questionDiscoveryService,
                                    SmeTestService testService,
                                    JdbcTemplate jdbcTemplate) {
        this.teacherRepository = teacherRepository;
        this.testRepository = testRepository;
        this.questionRepository = questionRepository;
        this.patternService = patternService;
        this.questionDiscoveryService = questionDiscoveryService;
        this.testService = testService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/exams")
    public List<SmeExamSummaryDto> listExams(HttpServletRequest request) {
        Long teacherId = resolveTeacherIdOrThrow();
        Set<Long> allowedSubjects = resolveTeacherSubjectIds(teacherId);
        if (allowedSubjects.isEmpty()) {
            return List.of();
        }
        return patternService.listExamSummaries().stream()
                .filter(summary -> isExamAllowedForTeacher(summary.getExamCode(), allowedSubjects))
                .collect(Collectors.toList());
    }

    @GetMapping("/exams/{examCode}/pattern")
    public SmeExamPatternResponse getExamPattern(HttpServletRequest request,
                                                 @PathVariable String examCode) {
        Long teacherId = resolveTeacherIdOrThrow();
        validateExamAllowedForTeacher(teacherId, examCode);
        return patternService.getPatternByExamCode(examCode);
    }

    @GetMapping("/subjects")
    public List<LookupOption> getAssignedSubjects(HttpServletRequest request) {
        Long teacherId = resolveTeacherIdOrThrow();
        return resolveTeacherSubjectIds(teacherId).stream()
                .map(subject -> {
                    LookupOption option = new LookupOption();
                    option.setId(subject);
                    option.setName(resolveSubjectName(subject));
                    return option;
                })
                .collect(Collectors.toList());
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
                                                     @RequestParam(required = false) Integer size,
                                                     @RequestParam(required = false, defaultValue = "true") boolean patternOnly) {
        Long teacherId = resolveTeacherIdOrThrow();
        Long effectiveSubjectId = subjectId;
        if (effectiveSubjectId == null) {
            Set<Long> allowed = resolveTeacherSubjectIds(teacherId);
            if (allowed.size() == 1) {
                effectiveSubjectId = allowed.iterator().next();
            } else {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "subjectId is required for teacher question search");
            }
        }
        validateSubjectSelection(teacherId, effectiveSubjectId);
        return questionDiscoveryService.searchQuestions(
                examCode, effectiveSubjectId, topicId, chapterId, difficulty, questionType, page, size, patternOnly
        );
    }

    @GetMapping("/questions/{questionId}")
    public SmeQuestionPreviewView getQuestionPreview(HttpServletRequest request,
                                                     @PathVariable Long questionId) {
        Long teacherId = resolveTeacherIdOrThrow();
        validateQuestionAllowed(teacherId, questionId);
        return questionDiscoveryService.getQuestionPreview(questionId);
    }

    @PostMapping("/tests")
    public SmeTestView createTest(HttpServletRequest request, @RequestBody SmeTestCreateRequest body) {
        Long teacherId = resolveTeacherIdOrThrow();
        validateExamAllowedForTeacher(teacherId, body == null ? null : body.getExamCode());
        return testService.createTest(body, teacherId);
    }

    @GetMapping("/tests")
    public Page<SmeTestView> listTests(HttpServletRequest request,
                                       @RequestParam(required = false) String status,
                                       @RequestParam(required = false) String examCode,
                                       @RequestParam(required = false) Integer page,
                                       @RequestParam(required = false) Integer size) {
        Long teacherId = resolveTeacherIdOrThrow();
        int safePage = page == null || page < 0 ? 0 : page;
        int safeSize = size == null || size <= 0 ? 20 : Math.min(size, 200);
        Pageable pageable = PageRequest.of(safePage, safeSize);

        Page<SmeTest> results;
        if (status != null && !status.isBlank()) {
            SmeTestStatus parsed = parseStatus(status);
            if (examCode != null && !examCode.isBlank()) {
                results = testRepository.findByDeletedAtIsNullAndCreatedByAndStatusAndExamCodeIgnoreCase(
                        teacherId, parsed, examCode.trim(), pageable);
            } else {
                results = testRepository.findByDeletedAtIsNullAndCreatedByAndStatus(teacherId, parsed, pageable);
            }
        } else if (examCode != null && !examCode.isBlank()) {
            results = testRepository.findByDeletedAtIsNullAndCreatedByAndExamCodeIgnoreCase(
                    teacherId, examCode.trim(), pageable);
        } else {
            results = testRepository.findByDeletedAtIsNullAndCreatedBy(teacherId, pageable);
        }

        return new PageImpl<>(
                testService.toTestResponses(results.getContent(), true),
                pageable,
                results.getTotalElements()
        );
    }

    @GetMapping("/tests/{testId}")
    public SmeTestView getTest(HttpServletRequest request, @PathVariable Long testId) {
        Long teacherId = resolveTeacherIdOrThrow();
        return testService.toTestResponse(resolveTeacherTestOrThrow(teacherId, testId), true);
    }

    @PutMapping("/tests/{testId}")
    public SmeTestView updateTest(HttpServletRequest request,
                                  @PathVariable Long testId,
                                  @RequestBody SmeTestUpdateRequest body) {
        Long teacherId = resolveTeacherIdOrThrow();
        resolveTeacherTestOrThrow(teacherId, testId);
        return testService.updateTest(testId, body, teacherId);
    }

    @PostMapping("/tests/{testId}/clone")
    public SmeTestView cloneTest(HttpServletRequest request, @PathVariable Long testId) {
        Long teacherId = resolveTeacherIdOrThrow();
        resolveTeacherTestOrThrow(teacherId, testId);
        return testService.cloneTest(testId, teacherId);
    }

    @PostMapping("/tests/{testId}/questions")
    public SmeTestView addQuestions(HttpServletRequest request,
                                    @PathVariable Long testId,
                                    @RequestBody SmeTestAddQuestionsRequest body) {
        Long teacherId = resolveTeacherIdOrThrow();
        resolveTeacherTestOrThrow(teacherId, testId);
        validateQuestionRequestsAllowed(teacherId, body == null ? null : body.getQuestions());
        return testService.addQuestions(testId, body, teacherId);
    }

    @PutMapping("/tests/{testId}/questions")
    public SmeTestView replaceQuestions(HttpServletRequest request,
                                        @PathVariable Long testId,
                                        @RequestBody SmeTestAddQuestionsRequest body) {
        Long teacherId = resolveTeacherIdOrThrow();
        resolveTeacherTestOrThrow(teacherId, testId);
        validateQuestionRequestsAllowed(teacherId, body == null ? null : body.getQuestions());
        return testService.replaceQuestions(testId, body, teacherId);
    }

    @DeleteMapping("/tests/{testId}/questions")
    public SmeTestView removeQuestions(HttpServletRequest request,
                                       @PathVariable Long testId,
                                       @RequestBody SmeTestRemoveQuestionsRequest body) {
        Long teacherId = resolveTeacherIdOrThrow();
        resolveTeacherTestOrThrow(teacherId, testId);
        return testService.removeQuestions(testId, body, teacherId);
    }

    @PostMapping("/tests/{testId}/questions/reset")
    public SmeTestView resetQuestions(HttpServletRequest request,
                                      @PathVariable Long testId,
                                      @RequestParam(required = false) Long version) {
        Long teacherId = resolveTeacherIdOrThrow();
        resolveTeacherTestOrThrow(teacherId, testId);
        return testService.resetQuestions(testId, version, teacherId);
    }

    @PostMapping("/tests/{testId}/questions/reorder")
    public SmeTestView reorderQuestions(HttpServletRequest request,
                                        @PathVariable Long testId,
                                        @RequestBody SmeTestReorderRequest body) {
        Long teacherId = resolveTeacherIdOrThrow();
        resolveTeacherTestOrThrow(teacherId, testId);
        return testService.reorderQuestions(testId, body, teacherId);
    }

    @PostMapping("/tests/{testId}/validate")
    public SmeTestValidateResponse validateTest(HttpServletRequest request, @PathVariable Long testId) {
        Long teacherId = resolveTeacherIdOrThrow();
        resolveTeacherTestOrThrow(teacherId, testId);
        return testService.validateTest(testId);
    }

    @PostMapping("/tests/{testId}/validate/section")
    public SmeTestValidateResponse validateSection(HttpServletRequest request,
                                                   @PathVariable Long testId,
                                                   @RequestParam Long subjectId,
                                                   @RequestParam(required = false) String sectionName) {
        Long teacherId = resolveTeacherIdOrThrow();
        validateSubjectSelection(teacherId, subjectId);
        resolveTeacherTestOrThrow(teacherId, testId);
        return testService.validateSection(testId, subjectId, sectionName);
    }

    @PostMapping("/tests/{testId}/publish")
    public SmeTestView publishTest(HttpServletRequest request,
                                   @PathVariable Long testId,
                                   @RequestBody SmeTestScheduleRequest body) {
        Long teacherId = resolveTeacherIdOrThrow();
        resolveTeacherTestOrThrow(teacherId, testId);
        return testService.publishTest(testId, body, teacherId);
    }

    @PutMapping("/tests/{testId}/publish")
    public SmeTestView updatePublishSchedule(HttpServletRequest request,
                                             @PathVariable Long testId,
                                             @RequestBody SmeTestScheduleRequest body) {
        Long teacherId = resolveTeacherIdOrThrow();
        resolveTeacherTestOrThrow(teacherId, testId);
        return testService.updatePublishSchedule(testId, body, teacherId);
    }

    @PostMapping("/tests/{testId}/unpublish")
    public SmeTestView unpublish(HttpServletRequest request,
                                 @PathVariable Long testId,
                                 @RequestParam(required = false) Long version) {
        Long teacherId = resolveTeacherIdOrThrow();
        resolveTeacherTestOrThrow(teacherId, testId);
        return testService.unpublish(testId, version, teacherId);
    }

    @DeleteMapping("/tests/{testId}")
    public void deleteTest(HttpServletRequest request,
                           @PathVariable Long testId,
                           @RequestParam(required = false) Long version) {
        Long teacherId = resolveTeacherIdOrThrow();
        resolveTeacherTestOrThrow(teacherId, testId);
        testService.softDelete(testId, version, teacherId);
    }

    @GetMapping("/tests/{testId}/progress")
    public SmeTestProgressResponse getProgress(HttpServletRequest request, @PathVariable Long testId) {
        Long teacherId = resolveTeacherIdOrThrow();
        resolveTeacherTestOrThrow(teacherId, testId);
        return testService.getProgress(testId);
    }

    @PostMapping("/tests/{testId}/suggestions")
    public SmeSuggestResponse suggestQuestions(HttpServletRequest request,
                                               @PathVariable Long testId,
                                               @RequestBody(required = false) SmeSuggestRequest body) {
        Long teacherId = resolveTeacherIdOrThrow();
        resolveTeacherTestOrThrow(teacherId, testId);
        return testService.suggestQuestions(testId, body, teacherId);
    }

    @GetMapping("/tests/{testId}/logs")
    public List<SmeAuditLogView> getAuditLogs(HttpServletRequest request,
                                              @PathVariable Long testId,
                                              @RequestParam(required = false) Integer page,
                                              @RequestParam(required = false) Integer size) {
        Long teacherId = resolveTeacherIdOrThrow();
        resolveTeacherTestOrThrow(teacherId, testId);
        return testService.getAuditLogs(testId, page, size);
    }

    @GetMapping("/tests/{testId}/preview")
    public List<SmeQuestionPreviewView> previewTest(HttpServletRequest request, @PathVariable Long testId) {
        Long teacherId = resolveTeacherIdOrThrow();
        resolveTeacherTestOrThrow(teacherId, testId);
        return testService.previewTestQuestions(testId);
    }

    private Long resolveTeacherIdOrThrow() {
        var authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        Long userId = null;
        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUserDetails userDetails) {
            userId = userDetails.getId();
        }
        String email = authentication.getName();
        if (userId == null && email != null && !email.isBlank()) {
            userId = teacherRepository.findUserIdByEmail(email).orElse(null);
        }
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unable to resolve user from JWT");
        }
        return teacherRepository.findUserIdByUserId(userId).orElse(userId);
    }

    private SmeTest resolveTeacherTestOrThrow(Long teacherId, Long testId) {
        return testRepository.findByIdAndDeletedAtIsNullAndCreatedBy(testId, teacherId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found"));
    }

    private Set<Long> resolveTeacherSubjectIds(Long teacherId) {
        Teacher teacher = teacherRepository.findByUserIdWithSubjects(teacherId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher not found"));
        if (teacher.getSubjects() == null || teacher.getSubjects().isEmpty()) {
            return Set.of();
        }
        return teacher.getSubjects().stream()
                .map(Subject::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private void validateSubjectSelection(Long teacherId, Long subjectId) {
        if (subjectId == null) {
            return;
        }
        Set<Long> allowed = resolveTeacherSubjectIds(teacherId);
        if (allowed.isEmpty() || !allowed.contains(subjectId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "subjectId is not assigned to this teacher");
        }
    }

    private void validateExamAllowedForTeacher(Long teacherId, String examCode) {
        if (examCode == null || examCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "examCode is required");
        }
        Set<Long> allowedSubjects = resolveTeacherSubjectIds(teacherId);
        if (allowedSubjects.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Teacher has no assigned subjects");
        }
        if (!isExamAllowedForTeacher(examCode, allowedSubjects)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Exam is not assigned to this teacher");
        }
    }

    private boolean isExamAllowedForTeacher(String examCode, Set<Long> allowedSubjects) {
        if (examCode == null || examCode.isBlank() || allowedSubjects == null || allowedSubjects.isEmpty()) {
            return false;
        }
        SmeExamPatternResponse pattern = patternService.getPatternByExamCode(examCode);
        List<SmeExamPatternResponse.SubjectPattern> subjects = pattern.getSubjects();
        if (subjects == null || subjects.isEmpty()) {
            return false;
        }
        return subjects.stream()
                .map(SmeExamPatternResponse.SubjectPattern::getSubjectId)
                .filter(Objects::nonNull)
                .anyMatch(allowedSubjects::contains);
    }

    private void validateQuestionAllowed(Long teacherId, Long questionId) {
        if (questionId == null) {
            return;
        }
        validateQuestionIdsAllowed(teacherId, List.of(questionId));
    }

    private void validateQuestionRequestsAllowed(Long teacherId, Collection<SmeTestQuestionAddRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return;
        }
        List<Long> questionIds = requests.stream()
                .map(SmeTestQuestionAddRequest::getQuestionId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        validateQuestionIdsAllowed(teacherId, questionIds);
    }

    private void validateQuestionIdsAllowed(Long teacherId, Collection<Long> questionIds) {
        if (questionIds == null || questionIds.isEmpty()) {
            return;
        }
        Set<Long> allowed = resolveTeacherSubjectIds(teacherId);
        if (allowed.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Teacher has no assigned subjects");
        }

        List<Question> questions = questionRepository.findByIdIn(questionIds.stream().distinct().toList());
        if (questions.size() != questionIds.stream().distinct().count()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No matching questions found");
        }

        for (Question question : questions) {
            Long subjectId = question.getSubjectId() == null ? null : question.getSubjectId().longValue();
            if (subjectId == null || !allowed.contains(subjectId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "One or more questions are outside your assigned subjects");
            }
        }
    }

    private String resolveSubjectName(Long subjectId) {
        if (subjectId == null) {
            return null;
        }
        return jdbcTemplate.query(
                "SELECT name FROM subjects WHERE id = ?",
                rs -> rs.next() ? rs.getString("name") : null,
                subjectId
        );
    }

    private SmeTestStatus parseStatus(String status) {
        try {
            return SmeTestStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status: " + status);
        }
    }
}
