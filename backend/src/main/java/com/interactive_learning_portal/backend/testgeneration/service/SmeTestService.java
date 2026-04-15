/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Contains business logic for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.service;

import com.interactive_learning_portal.backend.testgeneration.dto.*;
import com.interactive_learning_portal.backend.testgeneration.entity.Question;
import com.interactive_learning_portal.backend.testgeneration.entity.SmeTest;
import com.interactive_learning_portal.backend.testgeneration.entity.SmeTestAuditLog;
import com.interactive_learning_portal.backend.testgeneration.entity.SmeTestQuestion;
import com.interactive_learning_portal.backend.testgeneration.entity.Test;
import com.interactive_learning_portal.backend.testgeneration.entity.TestQuestion;
import com.interactive_learning_portal.backend.testgeneration.enums.SmeTestStatus;
import com.interactive_learning_portal.backend.testgeneration.enums.Status;
import com.interactive_learning_portal.backend.testgeneration.enums.TestType;
import com.interactive_learning_portal.backend.testgeneration.entity.QuestionOption;
import com.interactive_learning_portal.backend.coursemanagement.entity.ExamSubjects;
import com.interactive_learning_portal.backend.coursemanagement.repository.ExamSubjectRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.QuestionRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.QuestionOptionRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.SmeTestAuditLogRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.SmeTestRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.TestRepository;
import com.interactive_learning_portal.backend.testgeneration.util.SmeQuestionTypeUtil;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SmeTestService {

    private final SmeTestRepository testRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final SmeTestAuditLogRepository auditLogRepository;
    private final SmeExamPatternService patternService;
    private final TestRepository genericTestRepository;
    private final ExamSubjectRepository examSubjectRepository;
    private final JdbcTemplate jdbcTemplate;

    public SmeTestService(SmeTestRepository testRepository,
                          QuestionRepository questionRepository,
                          QuestionOptionRepository questionOptionRepository,
                          SmeTestAuditLogRepository auditLogRepository,
                          SmeExamPatternService patternService,
                          TestRepository genericTestRepository,
                          ExamSubjectRepository examSubjectRepository,
                          JdbcTemplate jdbcTemplate) {
        this.testRepository = testRepository;
        this.questionRepository = questionRepository;
        this.questionOptionRepository = questionOptionRepository;
        this.auditLogRepository = auditLogRepository;
        this.patternService = patternService;
        this.genericTestRepository = genericTestRepository;
        this.examSubjectRepository = examSubjectRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    // Purpose: Handles the createTest operation for this feature.
    // Inputs: SmeTestCreateRequest request, Long adminUserId
    // Output: SmeTestView
    public SmeTestView createTest(SmeTestCreateRequest request, Long adminUserId) {
        if (request == null || request.getExamCode() == null || request.getExamCode().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "examCode is required");
        }
        if (request.getTestName() == null || request.getTestName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "testName is required");
        }
        SmeExamPatternResponse pattern = patternService.getPatternByExamCode(request.getExamCode());
        Long examId = patternService.resolveExamIdByCodeStrict(request.getExamCode());

        SmeTest test = new SmeTest();
        test.setExamId(examId);
        test.setExamCode(request.getExamCode().trim().toUpperCase(Locale.ROOT));
        test.setTitle(request.getTestName().trim());
        test.setInstructions(request.getInstructions());
        test.setStatus(SmeTestStatus.DRAFT);
        test.setDurationMinutes(pattern.getDurationMinutes());
        test.setPatternVersion(pattern.getVersion());
        test.setCreatedBy(adminUserId);
        test.setCreatedAt(LocalDateTime.now());
        test.setUpdatedAt(LocalDateTime.now());
        boolean hasSchedule = applyOptionalSchedule(test, request);
        test.setStatus(hasSchedule ? resolvePublishStatus(test) : SmeTestStatus.DRAFT);

        test = testRepository.saveAndFlush(test);
        test.setTestNumber(buildTestNumber(test.getId()));
        test = testRepository.saveAndFlush(test);

        logAction(test, adminUserId, "CREATE", "Created SME test");
        return toView(test, pattern);
    }

    @Transactional
    // Purpose: Handles the updateTest operation for this feature.
    // Inputs: Long testId, SmeTestUpdateRequest request, Long adminUserId
    // Output: SmeTestView
    public SmeTestView updateTest(Long testId, SmeTestUpdateRequest request, Long adminUserId) {
        SmeTest test = resolveActiveTest(testId);
        ensureNotPublished(test);
        ensureVersionMatch(test, request == null ? null : request.getVersion());

        if (request != null) {
            if (request.getTestName() != null && !request.getTestName().isBlank()) {
                test.setTitle(request.getTestName().trim());
            }
            if (request.getInstructions() != null) {
                test.setInstructions(request.getInstructions());
            }
        }
        test.setUpdatedAt(LocalDateTime.now());
        test = testRepository.saveAndFlush(test);
        logAction(test, adminUserId, "UPDATE", "Updated test details");
        return toView(test, resolvePatternForView(test));
    }

    @Transactional
    // Purpose: Handles the cloneTest operation for this feature.
    // Inputs: Long testId, Long adminUserId
    // Output: SmeTestView
    public SmeTestView cloneTest(Long testId, Long adminUserId) {
        SmeTest original = resolveActiveTest(testId);
        SmeExamPatternResponse pattern = patternService.getPatternByExamCode(original.getExamCode());

        SmeTest clone = new SmeTest();
        clone.setExamId(original.getExamId());
        clone.setExamCode(original.getExamCode());
        clone.setTitle(original.getTitle() + " (Copy)");
        clone.setInstructions(original.getInstructions());
        clone.setStatus(SmeTestStatus.DRAFT);
        clone.setDurationMinutes(original.getDurationMinutes());
        clone.setPatternVersion(original.getPatternVersion());
        clone.setCreatedBy(adminUserId);
        clone.setCreatedAt(LocalDateTime.now());
        clone.setUpdatedAt(LocalDateTime.now());

        clone = testRepository.saveAndFlush(clone);
        clone.setTestNumber(buildTestNumber(clone.getId()));
        clone = testRepository.saveAndFlush(clone);

        if (original.getTestQuestions() != null) {
            for (SmeTestQuestion tq : original.getTestQuestions()) {
                SmeTestQuestion copy = new SmeTestQuestion();
                copy.setTest(clone);
                copy.setQuestion(tq.getQuestion());
                copy.setSubjectId(tq.getSubjectId());
                copy.setSectionName(tq.getSectionName());
                copy.setQuestionType(tq.getQuestionType());
                copy.setMarks(tq.getMarks());
                copy.setNegativeMarks(tq.getNegativeMarks());
                copy.setDisplayOrder(tq.getDisplayOrder());
                copy.setAddedBy(adminUserId);
                copy.setAddedAt(LocalDateTime.now());
                clone.addTestQuestion(copy);
            }
        }
        clone = testRepository.saveAndFlush(clone);

        logAction(clone, adminUserId, "CLONE", "Cloned from test " + original.getTestNumber());
        return toView(clone, pattern);
    }

    // Purpose: Handles the getTest operation for this feature.
    // Inputs: Long testId
    // Output: SmeTestView
    public SmeTestView getTest(Long testId) {
        SmeTest test = resolveActiveTest(testId);
        return toView(test, resolvePatternForView(test));
    }

    // Purpose: Exposes test-to-view mapping for controllers that already resolved access.
    // Inputs: SmeTest test, boolean includeQuestions
    // Output: SmeTestView
    public SmeTestView toTestResponse(SmeTest test, boolean includeQuestions) {
        return toView(test, patternService.getPatternByExamCode(test.getExamCode()));
    }

    // Purpose: Exposes bulk test-to-view mapping for controllers that already resolved access.
    // Inputs: List<SmeTest> tests, boolean includeQuestions
    // Output: List<SmeTestView>
    public List<SmeTestView> toTestResponses(List<SmeTest> tests, boolean includeQuestions) {
        if (tests == null || tests.isEmpty()) {
            return List.of();
        }
        return tests.stream()
                .map(test -> toTestResponse(test, includeQuestions))
                .collect(Collectors.toList());
    }

    // Purpose: Handles the listTests operation for this feature.
    // Inputs: String status, String examCode, Integer page, Integer size
    // Output: Page<SmeTestView>
    public Page<SmeTestView> listTests(String status,
                                       String examCode,
                                       Integer page,
                                       Integer size) {
        int safePage = page == null || page < 0 ? 0 : page;
        int safeSize = size == null || size <= 0 ? 20 : Math.min(size, 200);

        Page<SmeTest> results;
        if (status != null && !status.isBlank()) {
            SmeTestStatus parsed = parseStatus(status);
            if (examCode != null && !examCode.isBlank()) {
                results = testRepository.findByDeletedAtIsNullAndStatusAndExamCodeIgnoreCase(
                        parsed, examCode.trim(), PageRequest.of(safePage, safeSize));
            } else {
                results = testRepository.findByDeletedAtIsNullAndStatus(parsed, PageRequest.of(safePage, safeSize));
            }
        } else if (examCode != null && !examCode.isBlank()) {
            results = testRepository.findByDeletedAtIsNullAndExamCodeIgnoreCase(examCode.trim(), PageRequest.of(safePage, safeSize));
        } else {
            results = testRepository.findByDeletedAtIsNull(PageRequest.of(safePage, safeSize));
        }

        Map<String, SmeExamPatternResponse> patternCache = new HashMap<>();
        return results.map(test -> {
            String cacheKey = test == null ? null : test.getExamCode();
            SmeExamPatternResponse pattern = patternCache.get(cacheKey);
            if (pattern == null) {
                pattern = resolvePatternForView(test);
                patternCache.put(cacheKey, pattern);
            }
            return toView(test, pattern);
        });
    }

    // Purpose: Handles the listStudentVisibleTests operation for this feature.
    // Inputs: None
    // Output: List<SmeTestView>
    public List<SmeStudentTestSummaryView> listStudentVisibleTests() {
        return testRepository.findStudentVisibleTests(List.of(SmeTestStatus.SCHEDULED, SmeTestStatus.PUBLISHED))
                .stream()
                .sorted(Comparator.comparing(SmeStudentTestSummaryView::getStartAt, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(SmeStudentTestSummaryView::getTestId, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    // Purpose: Handles the getStudentVisibleTest operation for this feature.
    // Inputs: Long testId
    // Output: SmeStudentTestSummaryView
    public SmeStudentTestSummaryView getStudentVisibleTest(Long testId) {
        SmeStudentTestSummaryView test = testRepository.findStudentVisibleTestById(
                        testId,
                        List.of(SmeTestStatus.SCHEDULED, SmeTestStatus.PUBLISHED)
                )
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found"));
        ensureStudentCanView(test);
        return test;
    }

    // Purpose: Handles the launchStudentTest operation for this feature.
    // Inputs: Long testId, Long studentId
    // Output: StudentSmeTestLaunchResponse
    @Transactional
    public StudentSmeTestLaunchResponse launchStudentTest(Long testId, Long studentId) {
        SmeTest test = resolveActiveTest(testId);
        ensureStudentVisible(test);

        String generatedTitle = buildStudentTestTitle(test);
        Test genericTest = genericTestRepository.findByTitleIgnoreCase(generatedTitle)
                .orElseGet(() -> createGenericStudentTest(test, generatedTitle, studentId));

        StudentSmeTestLaunchResponse response = new StudentSmeTestLaunchResponse();
        response.setTestId(genericTest.getId());
        response.setTestName(test.getTitle());
        return response;
    }

    @Transactional
    // Purpose: Handles the addQuestions operation for this feature.
    // Inputs: Long testId, SmeTestAddQuestionsRequest request, Long adminUserId
    // Output: SmeTestView
    public SmeTestView addQuestions(Long testId, SmeTestAddQuestionsRequest request, Long adminUserId) {
        SmeTest test = resolveActiveTest(testId);
        ensureNotPublished(test);
        ensureVersionMatch(test, request == null ? null : request.getVersion());

        if (request == null || request.getQuestions() == null || request.getQuestions().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questions are required");
        }

        List<Long> questionIds = request.getQuestions().stream()
                .map(SmeTestQuestionAddRequest::getQuestionId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (questionIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionIds are required");
        }

        List<Question> questions = questionRepository.findByIdIn(questionIds);
        if (questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No matching questions found");
        }
        Map<Long, Question> questionMap = questions.stream()
                .collect(Collectors.toMap(Question::getId, q -> q));

        SmeExamPatternResponse pattern = patternService.getPatternByExamCode(test.getExamCode());
        Map<SectionKey, SmeExamPatternResponse.SectionPattern> sectionMap = toSectionMap(pattern);

        List<SmeTestQuestion> existing = test.getTestQuestions();
        Map<SectionKey, Long> currentCounts = countBySection(existing);

        int nextDisplayOrder = existing.size() + 1;
        for (SmeTestQuestionAddRequest addRequest : request.getQuestions()) {
            Long qid = addRequest == null ? null : addRequest.getQuestionId();
            if (qid == null) {
                continue;
            }
            Question question = questionMap.get(qid);
            if (question == null) {
                continue;
            }
            boolean alreadyExists = existing.stream().anyMatch(tq -> tq.getQuestion() != null
                    && qid.equals(tq.getQuestion().getId()));
            if (alreadyExists) {
                continue;
            }
            validateQuestionMatchesPattern(test, question, addRequest.getSectionName(), sectionMap, currentCounts);
            SectionKey key = resolveSectionKey(question, addRequest.getSectionName(), sectionMap);
            SmeExamPatternResponse.SectionPattern sectionPattern = sectionMap.get(key);

            SmeTestQuestion tq = new SmeTestQuestion();
            tq.setTest(test);
            tq.setQuestion(question);
            tq.setSubjectId(question.getSubjectId() == null ? null : question.getSubjectId().longValue());
            tq.setSectionName(sectionPattern == null ? addRequest.getSectionName() : sectionPattern.getSectionName());
            tq.setQuestionType(sectionPattern == null
                    ? SmeQuestionTypeUtil.normalizeSmeType(question.getQuestionType())
                    : sectionPattern.getQuestionType());
            tq.setMarks(sectionPattern == null ? question.getMarks() : sectionPattern.getMarksPerQuestion());
            tq.setNegativeMarks(sectionPattern == null || sectionPattern.getNegativeMarks() == null
                    ? null
                    : sectionPattern.getNegativeMarks().intValue());
            tq.setDisplayOrder(nextDisplayOrder++);
            tq.setAddedBy(adminUserId);
            tq.setAddedAt(LocalDateTime.now());
            test.addTestQuestion(tq);

            currentCounts.put(key, currentCounts.getOrDefault(key, 0L) + 1);
        }

        if (existing.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No questions added");
        }

        test.setUpdatedAt(LocalDateTime.now());
        test = testRepository.saveAndFlush(test);
        logAction(test, adminUserId, "ADD_QUESTIONS", "Added " + request.getQuestions().size() + " questions");
        return toView(test, pattern);
    }

    @Transactional
    // Purpose: Handles the replaceQuestions operation for this feature.
    // Inputs: Long testId, SmeTestAddQuestionsRequest request, Long adminUserId
    // Output: SmeTestView
    public SmeTestView replaceQuestions(Long testId, SmeTestAddQuestionsRequest request, Long adminUserId) {
        SmeTest test = resolveActiveTest(testId);
        ensureNotPublished(test);
        ensureVersionMatch(test, request == null ? null : request.getVersion());

        List<SmeTestQuestionAddRequest> incoming = request == null ? null : request.getQuestions();
        if (incoming == null) {
            incoming = List.of();
        }
        test.clearTestQuestions();
        testRepository.saveAndFlush(test);

        SmeTestAddQuestionsRequest addRequest = new SmeTestAddQuestionsRequest();
        addRequest.setQuestions(incoming);
        addRequest.setVersion(test.getVersion());
        return addQuestions(testId, addRequest, adminUserId);
    }

    @Transactional
    // Purpose: Handles the removeQuestions operation for this feature.
    // Inputs: Long testId, SmeTestRemoveQuestionsRequest request, Long adminUserId
    // Output: SmeTestView
    public SmeTestView removeQuestions(Long testId, SmeTestRemoveQuestionsRequest request, Long adminUserId) {
        SmeTest test = resolveActiveTest(testId);
        ensureNotPublished(test);
        ensureVersionMatch(test, request == null ? null : request.getVersion());

        List<Long> ids = request == null ? null : request.getQuestionIds();
        if (ids == null || ids.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionIds are required");
        }

        List<SmeTestQuestion> existing = test.getTestQuestions();
        Set<Long> idSet = ids.stream().filter(Objects::nonNull).collect(Collectors.toSet());

        existing.removeIf(tq -> {
            boolean shouldRemove = tq.getQuestion() != null && idSet.contains(tq.getQuestion().getId());
            if (shouldRemove) {
                tq.setTest(null);
            }
            return shouldRemove;
        });

        int order = 1;
        for (SmeTestQuestion tq : existing) {
            tq.setDisplayOrder(order++);
        }

        test.setUpdatedAt(LocalDateTime.now());
        test = testRepository.saveAndFlush(test);
        logAction(test, adminUserId, "REMOVE_QUESTIONS", "Removed " + ids.size() + " questions");
        return toView(test, resolvePatternForView(test));
    }

    @Transactional
    // Purpose: Handles the resetQuestions operation for this feature.
    // Inputs: Long testId, Long version, Long adminUserId
    // Output: SmeTestView
    public SmeTestView resetQuestions(Long testId, Long version, Long adminUserId) {
        SmeTest test = resolveActiveTest(testId);
        ensureNotPublished(test);
        ensureVersionMatch(test, version);

        test.clearTestQuestions();
        test.setUpdatedAt(LocalDateTime.now());
        test = testRepository.saveAndFlush(test);
        logAction(test, adminUserId, "RESET_QUESTIONS", "Cleared all questions");
        return toView(test, resolvePatternForView(test));
    }

    @Transactional
    // Purpose: Handles the reorderQuestions operation for this feature.
    // Inputs: Long testId, SmeTestReorderRequest request, Long adminUserId
    // Output: SmeTestView
    public SmeTestView reorderQuestions(Long testId, SmeTestReorderRequest request, Long adminUserId) {
        SmeTest test = resolveActiveTest(testId);
        ensureNotPublished(test);
        ensureVersionMatch(test, request == null ? null : request.getVersion());

        List<Long> orderIds = request == null ? null : request.getQuestionIds();
        if (orderIds == null || orderIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionIds are required");
        }

        List<SmeTestQuestion> existing = test.getTestQuestions() == null
                ? new ArrayList<>()
                : new ArrayList<>(test.getTestQuestions());
        Map<Long, SmeTestQuestion> map = existing.stream()
                .filter(tq -> tq.getQuestion() != null)
                .collect(Collectors.toMap(tq -> tq.getQuestion().getId(), tq -> tq));

        if (map.size() != orderIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionIds must include all questions");
        }

        int index = 1;
        for (Long qid : orderIds) {
            SmeTestQuestion tq = map.get(qid);
            if (tq == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid question id in order list");
            }
            tq.setDisplayOrder(index++);
        }
        test.setUpdatedAt(LocalDateTime.now());
        test = testRepository.saveAndFlush(test);
        logAction(test, adminUserId, "REORDER", "Reordered questions");
        return toView(test, resolvePatternForView(test));
    }
    // Purpose: Handles the validateTest operation for this feature.
    // Inputs: Long testId
    // Output: SmeTestValidateResponse
    public SmeTestValidateResponse validateTest(Long testId) {
        SmeTest test = resolveActiveTest(testId);
        SmeExamPatternResponse pattern = patternService.getPatternByExamCode(test.getExamCode());
        return validateAgainstPattern(test, pattern, null, null);
    }

    // Purpose: Handles the validateSection operation for this feature.
    // Inputs: Long testId, Long subjectId, String sectionName
    // Output: SmeTestValidateResponse
    public SmeTestValidateResponse validateSection(Long testId, Long subjectId, String sectionName) {
        SmeTest test = resolveActiveTest(testId);
        SmeExamPatternResponse pattern = patternService.getPatternByExamCode(test.getExamCode());
        return validateAgainstPattern(test, pattern, subjectId, sectionName);
    }

    @Transactional
    // Purpose: Handles the publishTest operation for this feature.
    // Inputs: Long testId, SmeTestScheduleRequest request, Long adminUserId
    // Output: SmeTestView
    public SmeTestView publishTest(Long testId, SmeTestScheduleRequest request, Long adminUserId) {
        SmeTest test = resolveActiveTest(testId);
        ensureVersionMatch(test, request == null ? null : request.getVersion());
        if (test.getStatus() == SmeTestStatus.PUBLISHED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Test already published");
        }

        SmeTestValidateResponse validation = validateTest(testId);
        if (!validation.isValid()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, String.join("; ", validation.getErrors()));
        }

        applySchedule(test, request);
        test.setStatus(resolvePublishStatus(test));
        test.setUpdatedAt(LocalDateTime.now());
        test = testRepository.saveAndFlush(test);
        logAction(test, adminUserId, "PUBLISH", "Published test schedule");
        return toView(test, resolvePatternForView(test));
    }

    @Transactional
    // Purpose: Handles the updatePublishSchedule operation for this feature.
    // Inputs: Long testId, SmeTestScheduleRequest request, Long adminUserId
    // Output: SmeTestView
    public SmeTestView updatePublishSchedule(Long testId, SmeTestScheduleRequest request, Long adminUserId) {
        SmeTest test = resolveActiveTest(testId);
        ensureVersionMatch(test, request == null ? null : request.getVersion());
        if (test.getStatus() == SmeTestStatus.DRAFT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Test is not published");
        }
        applySchedule(test, request);
        test.setStatus(resolvePublishStatus(test));
        test.setUpdatedAt(LocalDateTime.now());
        test = testRepository.saveAndFlush(test);
        logAction(test, adminUserId, "RESCHEDULE", "Updated publish schedule");
        return toView(test, resolvePatternForView(test));
    }

    @Transactional
    // Purpose: Handles the unpublish operation for this feature.
    // Inputs: Long testId, Long version, Long adminUserId
    // Output: SmeTestView
    public SmeTestView unpublish(Long testId, Long version, Long adminUserId) {
        SmeTest test = resolveActiveTest(testId);
        ensureVersionMatch(test, version);
        test.setStatus(SmeTestStatus.DRAFT);
        test.setStartAt(null);
        test.setEndAt(null);
        test.setTimezone(null);
        test.setUpdatedAt(LocalDateTime.now());
        test = testRepository.saveAndFlush(test);
        logAction(test, adminUserId, "UNPUBLISH", "Unpublished test");
        return toView(test, resolvePatternForView(test));
    }

    @Transactional
    // Purpose: Handles the softDelete operation for this feature.
    // Inputs: Long testId, Long version, Long adminUserId
    // Output: void
    public void softDelete(Long testId, Long version, Long adminUserId) {
        SmeTest test = resolveActiveTest(testId);
        ensureVersionMatch(test, version);
        test.setDeletedAt(LocalDateTime.now());
        test.setUpdatedAt(LocalDateTime.now());
        testRepository.saveAndFlush(test);
        logAction(test, adminUserId, "DELETE", "Soft deleted test");
    }

    // Purpose: Handles the getProgress operation for this feature.
    // Inputs: Long testId
    // Output: SmeTestProgressResponse
    public SmeTestProgressResponse getProgress(Long testId) {
        SmeTest test = resolveActiveTest(testId);
        SmeExamPatternResponse pattern = patternService.getPatternByExamCode(test.getExamCode());
        SmeTestProgressResponse response = new SmeTestProgressResponse();
        response.setSubjects(buildProgress(pattern, test.getTestQuestions()));
        return response;
    }

    // Purpose: Handles the suggestQuestions operation for this feature.
    // Inputs: Long testId, SmeSuggestRequest request, Long adminUserId
    // Output: SmeSuggestResponse
    public SmeSuggestResponse suggestQuestions(Long testId, SmeSuggestRequest request, Long adminUserId) {
        SmeTest test = resolveActiveTest(testId);
        ensureNotPublished(test);
        SmeExamPatternResponse pattern = patternService.getPatternByExamCode(test.getExamCode());
        Map<SectionKey, SmeExamPatternResponse.SectionPattern> sectionMap = toSectionMap(pattern);

        List<SmeTestQuestion> existing = test.getTestQuestions() == null
                ? new ArrayList<>()
                : new ArrayList<>(test.getTestQuestions());
        Map<SectionKey, Long> currentCounts = countBySection(existing);
        Set<Long> existingQuestionIds = existing.stream()
                .filter(tq -> tq.getQuestion() != null && tq.getQuestion().getId() != null)
                .map(tq -> tq.getQuestion().getId())
                .collect(Collectors.toSet());

        List<SmeSuggestSectionResponse> sectionResponses = new ArrayList<>();
        List<SmeTestQuestionAddRequest> toApply = request != null && request.isApply()
                ? new ArrayList<>()
                : List.of();
        for (Map.Entry<SectionKey, SmeExamPatternResponse.SectionPattern> entry : sectionMap.entrySet()) {
            SectionKey key = entry.getKey();
            SmeExamPatternResponse.SectionPattern section = entry.getValue();
            long added = currentCounts.getOrDefault(key, 0L);
            int required = section.getQuestionCount() == null ? 0 : section.getQuestionCount();
            int remaining = Math.max(0, required - (int) added);
            if (request != null && request.getMaxPerSection() != null && request.getMaxPerSection() > 0) {
                remaining = Math.min(remaining, request.getMaxPerSection());
            }

            List<Long> candidates = findCandidateQuestions(test, key, request);
            candidates.removeIf(existingQuestionIds::contains);
            Collections.shuffle(candidates);
            List<Long> suggested = candidates.stream().limit(remaining).collect(Collectors.toList());

            SmeSuggestSectionResponse sectionResponse = new SmeSuggestSectionResponse();
            sectionResponse.setSubjectId(key.subjectId());
            sectionResponse.setSubjectName(resolveSubjectName(key.subjectId()));
            sectionResponse.setSectionName(section.getSectionName());
            sectionResponse.setQuestionType(section.getQuestionType());
            sectionResponse.setRequiredCount(required);
            sectionResponse.setAddedCount((int) added);
            sectionResponse.setSuggestedCount(suggested.size());
            sectionResponse.setQuestionIds(suggested);
            sectionResponses.add(sectionResponse);

            if (request != null && request.isApply() && !suggested.isEmpty()) {
                List<SmeTestQuestionAddRequest> addItems = suggested.stream().map(id -> {
                    SmeTestQuestionAddRequest item = new SmeTestQuestionAddRequest();
                    item.setQuestionId(id);
                    item.setSectionName(section.getSectionName());
                    return item;
                }).collect(Collectors.toList());
                toApply.addAll(addItems);
            }
        }

        SmeSuggestResponse response = new SmeSuggestResponse();
        response.setSections(sectionResponses);
        if (request != null && request.isApply() && !toApply.isEmpty()) {
            SmeTestAddQuestionsRequest addRequest = new SmeTestAddQuestionsRequest();
            addRequest.setQuestions(toApply);
            addRequest.setVersion(test.getVersion());
            addQuestions(testId, addRequest, adminUserId);
        }
        return response;
    }

    // Purpose: Handles the getAuditLogs operation for this feature.
    // Inputs: Long testId, Integer page, Integer size
    // Output: List<SmeAuditLogView>
    public List<SmeAuditLogView> getAuditLogs(Long testId, Integer page, Integer size) {
        int safePage = page == null || page < 0 ? 0 : page;
        int safeSize = size == null || size <= 0 ? 20 : Math.min(size, 200);
        Page<SmeTestAuditLog> logs = auditLogRepository.findByTestIdOrderByCreatedAtDesc(
                testId, PageRequest.of(safePage, safeSize));
        return logs.stream().map(this::toAuditView).collect(Collectors.toList());
    }

    // Purpose: Handles the previewTestQuestions operation for this feature.
    // Inputs: Long testId
    // Output: List<SmeQuestionPreviewView>
    public List<SmeQuestionPreviewView> previewTestQuestions(Long testId) {
        SmeTest test = resolveActiveTest(testId);
        List<SmeTestQuestion> testQuestions = test.getTestQuestions() == null
                ? List.of()
                : new ArrayList<>(test.getTestQuestions());
        testQuestions.sort(Comparator.comparing(SmeTestQuestion::getDisplayOrder, Comparator.nullsLast(Integer::compareTo)));
        List<Long> questionIds = testQuestions.stream()
                .filter(tq -> tq.getQuestion() != null && tq.getQuestion().getId() != null)
                .map(tq -> tq.getQuestion().getId())
                .collect(Collectors.toList());
        if (questionIds.isEmpty()) {
            return List.of();
        }
        List<Question> questions = questionRepository.findByIdIn(questionIds);
        Map<Long, Question> map = questions.stream().collect(Collectors.toMap(Question::getId, q -> q));
        List<SmeQuestionPreviewView> views = new ArrayList<>();
        for (Long id : questionIds) {
            Question q = map.get(id);
            if (q == null) {
                continue;
            }
            SmeQuestionPreviewView view = new SmeQuestionPreviewView();
            view.setQuestionId(q.getId());
            view.setExamId(q.getExamId());
            view.setSubjectId(q.getSubjectId());
            view.setTopicId(q.getTopicId());
            view.setChapterId(q.getChapterId());
            view.setQuestionText(q.getQuestionText());
            view.setQuestionType(SmeQuestionTypeUtil.normalizeSmeType(q.getQuestionType()));
            view.setDifficulty(q.getDifficulty());
            view.setMarks(q.getMarks());
            view.setContentFormat(com.interactive_learning_portal.backend.testgeneration.util.ContentFormatUtil.infer(q.getQuestionText()).name());
            List<QuestionOption> options = questionOptionRepository.findByQuestionId(q.getId());
            List<SmeQuestionOptionView> optionViews = options.stream()
                    .map(option -> {
                        SmeQuestionOptionView opt = new SmeQuestionOptionView();
                        opt.setOptionId(option.getId());
                        opt.setOptionText(option.getOptionText());
                        opt.setOptionImageUrl(option.getOptionImageUrl());
                        opt.setCorrect(option.isCorrect());
                        return opt;
                    })
                    .collect(Collectors.toList());
            view.setOptions(optionViews);
            views.add(view);
        }
        return views;
    }
    // Purpose: Handles the ensureNotPublished operation for this feature.
    // Inputs: SmeTest test
    // Output: void
    private void ensureNotPublished(SmeTest test) {
        if (test.getStatus() == SmeTestStatus.PUBLISHED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Published tests are locked");
        }
    }

    // Purpose: Handles the ensureVersionMatch operation for this feature.
    // Inputs: SmeTest test, Long version
    // Output: void
    private void ensureVersionMatch(SmeTest test, Long version) {
        if (version == null) {
            return;
        }
        if (!version.equals(test.getVersion())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Test was updated by another user");
        }
    }

    // Purpose: Handles the resolveActiveTest operation for this feature.
    // Inputs: Long testId
    // Output: SmeTest
    private SmeTest resolveActiveTest(Long testId) {
        return testRepository.findByIdAndDeletedAtIsNull(testId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found"));
    }

    // Purpose: Ensures a student can only access published or scheduled tests.
    // Inputs: SmeTest test
    // Output: void
    private void ensureStudentVisible(SmeTest test) {
        if (test == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found");
        }
        if (test.getStatus() != SmeTestStatus.SCHEDULED && test.getStatus() != SmeTestStatus.PUBLISHED) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Test is not available for students");
        }
        LocalDateTime now = LocalDateTime.now();
        if (test.getStartAt() != null && now.isBefore(test.getStartAt())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Test has not started yet");
        }
        if (test.getEndAt() != null && now.isAfter(test.getEndAt())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Test has ended");
        }
    }

    // Purpose: Ensures a student can view published or scheduled test details.
    // Inputs: SmeStudentTestSummaryView test
    // Output: void
    private void ensureStudentCanView(SmeStudentTestSummaryView test) {
        if (test == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found");
        }
        if (test.getStatus() != SmeTestStatus.SCHEDULED && test.getStatus() != SmeTestStatus.PUBLISHED) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Test is not available for students");
        }
    }

    // Purpose: Builds a stable title for the generated student-facing generic test.
    // Inputs: SmeTest test
    // Output: String
    private String buildStudentTestTitle(SmeTest test) {
        return "SME_SCHEDULED_" + (test.getId() == null ? 0 : test.getId()) + "_" + test.getTitle();
    }

    // Purpose: Creates or reuses the generic test used by the existing exam runner.
    // Inputs: SmeTest test, String generatedTitle, Long studentId
    // Output: Test
    private Test createGenericStudentTest(SmeTest test, String generatedTitle, Long studentId) {
        Test genericTest = new Test();
        genericTest.setTitle(generatedTitle);
        genericTest.setTestType(TestType.EXAM);
        genericTest.setStatus(Status.PUBLISHED);
        genericTest.setCreatedAt(LocalDateTime.now());
        genericTest.setCreatedBy(studentId != null ? studentId : 1L);
        genericTest.setCreatedRole("STUDENT");
        genericTest.setCourseId(resolveGenericCourseId(test));
        genericTest.setExamId(test.getExamId());
        attachGenericTestSubjectMapping(genericTest, test);
        genericTest.setDurationMinutes(test.getDurationMinutes());

        List<TestQuestion> copiedQuestions = new ArrayList<>();
        if (test.getTestQuestions() != null) {
            List<SmeTestQuestion> sorted = new ArrayList<>(test.getTestQuestions());
            sorted.sort(Comparator.comparing(SmeTestQuestion::getDisplayOrder, Comparator.nullsLast(Integer::compareTo)));

            for (SmeTestQuestion smeQuestion : sorted) {
                if (smeQuestion.getQuestion() == null) {
                    continue;
                }
                TestQuestion copied = new TestQuestion();
                copied.setTest(genericTest);
                copied.setQuestion(smeQuestion.getQuestion());
                copied.setMarks(smeQuestion.getMarks() != null ? smeQuestion.getMarks() : 1);
                copied.setDisplayOrder(smeQuestion.getDisplayOrder());
                copiedQuestions.add(copied);
            }
        }

        genericTest.setTestQuestions(copiedQuestions);
        genericTest.setTotalQuestions(copiedQuestions.size());
        int totalMarks = copiedQuestions.stream()
                .mapToInt(tq -> tq.getMarks() != null ? tq.getMarks() : 1)
                .sum();
        genericTest.setTotalMarks(totalMarks);

        return genericTestRepository.saveAndFlush(genericTest);
    }

    // Purpose: Attaches the test subject mapping when the scheduled test belongs to one subject.
    // Inputs: Test genericTest, SmeTest sourceTest
    // Output: void
    private void attachGenericTestSubjectMapping(Test genericTest, SmeTest sourceTest) {
        if (genericTest == null || sourceTest == null || sourceTest.getExamId() == null || sourceTest.getTestQuestions() == null) {
            return;
        }

        Set<Long> subjectIds = sourceTest.getTestQuestions().stream()
                .map(SmeTestQuestion::getSubjectId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (subjectIds.size() != 1) {
            return;
        }

        Long subjectId = subjectIds.iterator().next();
        ExamSubjects mapping = examSubjectRepository.findByExamIdAndSubjectId(sourceTest.getExamId(), subjectId).orElse(null);
        if (mapping != null) {
            genericTest.setExamSubjectMapping(mapping);
        }
    }

    // Purpose: Resolves a valid course id for the generated student-facing generic test.
    // Inputs: SmeTest test
    // Output: Long
    private Long resolveGenericCourseId(SmeTest test) {
        if (test == null || test.getTestQuestions() == null) {
            return 1L;
        }

        for (SmeTestQuestion testQuestion : test.getTestQuestions()) {
            if (testQuestion == null || testQuestion.getQuestion() == null || testQuestion.getQuestion().getCourseId() == null) {
                continue;
            }
            return testQuestion.getQuestion().getCourseId().longValue();
        }

        return 1L;
    }

    // Purpose: Handles the buildTestNumber operation for this feature.
    // Inputs: Long testId
    // Output: String
    private String buildTestNumber(Long testId) {
        int year = LocalDateTime.now().getYear();
        return String.format("SME-%d-%04d", year, testId == null ? 0 : testId);
    }

    // Purpose: Handles the resolvePublishStatus operation for this feature.
    // Inputs: SmeTest test
    // Output: SmeTestStatus
    private SmeTestStatus resolvePublishStatus(SmeTest test) {
        if (test.getStartAt() != null && test.getStartAt().isAfter(LocalDateTime.now())) {
            return SmeTestStatus.SCHEDULED;
        }
        return SmeTestStatus.PUBLISHED;
    }

    // Purpose: Handles the applySchedule operation for this feature.
    // Inputs: SmeTest test, SmeTestScheduleRequest request
    // Output: void
    private void applySchedule(SmeTest test, SmeTestScheduleRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "schedule is required");
        }
        String timezone = request.getTimezone();
        if (timezone == null || timezone.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "timezone is required");
        }
        try {
            ZoneId.of(timezone.trim());
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid timezone: " + timezone);
        }

        LocalDateTime startAt = parseDateTime(request.getStartAt(), "startAt");
        LocalDateTime endAt = parseDateTime(request.getEndAt(), "endAt");
        if (startAt != null && endAt != null && !startAt.isBefore(endAt)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "startAt must be before endAt");
        }
        test.setTimezone(timezone);
        test.setStartAt(startAt);
        test.setEndAt(endAt);
    }

    // Purpose: Handles the applyOptionalSchedule operation for this feature.
    // Inputs: SmeTest test, SmeTestCreateRequest request
    // Output: void
    private boolean applyOptionalSchedule(SmeTest test, SmeTestCreateRequest request) {
        if (request == null) {
            return false;
        }

        boolean hasStart = request.getStartAt() != null && !request.getStartAt().isBlank();
        boolean hasEnd = request.getEndAt() != null && !request.getEndAt().isBlank();
        boolean hasTimezone = request.getTimezone() != null && !request.getTimezone().isBlank();

        if (!hasStart && !hasEnd && !hasTimezone) {
            return false;
        }

        if (!(hasStart && hasEnd && hasTimezone)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "startAt, endAt, and timezone are required together"
            );
        }

        String timezone = request.getTimezone().trim();
        try {
            ZoneId.of(timezone);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid timezone: " + request.getTimezone());
        }

        LocalDateTime startAt = parseDateTime(request.getStartAt(), "startAt");
        LocalDateTime endAt = parseDateTime(request.getEndAt(), "endAt");
        if (!startAt.isBefore(endAt)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "startAt must be before endAt");
        }

        test.setStartAt(startAt);
        test.setEndAt(endAt);
        test.setTimezone(timezone);
        return true;
    }

    // Purpose: Handles the parseDateTime operation for this feature.
    // Inputs: String value, String field
    // Output: LocalDateTime
    private LocalDateTime parseDateTime(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required");
        }
        try {
            return OffsetDateTime.parse(value).toLocalDateTime();
        } catch (DateTimeParseException ex) {
            try {
                return LocalDateTime.parse(value);
            } catch (DateTimeParseException inner) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid " + field + " format");
            }
        }
    }

    // Purpose: Handles the parseStatus operation for this feature.
    // Inputs: String status
    // Output: SmeTestStatus
    private SmeTestStatus parseStatus(String status) {
        try {
            return SmeTestStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status: " + status);
        }
    }

    // Purpose: Handles the validateQuestionMatchesPattern operation for this feature.
    // Inputs: SmeTest test, Question question, String requestedSection, Map<SectionKey, SmeExamPatternResponse.SectionPattern> sectionMap, Map<SectionKey, Long> currentCounts
    // Output: void
    private void validateQuestionMatchesPattern(SmeTest test,
                                                Question question,
                                                String requestedSection,
                                                Map<SectionKey, SmeExamPatternResponse.SectionPattern> sectionMap,
                                                Map<SectionKey, Long> currentCounts) {
        if (question.getExamId() != null && test.getExamId() != null
                && !Objects.equals(question.getExamId().longValue(), test.getExamId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question does not match exam");
        }
        SectionKey key = resolveSectionKey(question, requestedSection, sectionMap);
        SmeExamPatternResponse.SectionPattern section = sectionMap.get(key);
        if (section == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question does not match exam pattern");
        }
        long added = currentCounts.getOrDefault(key, 0L);
        int required = section.getQuestionCount() == null ? 0 : section.getQuestionCount();
        if (required > 0 && added >= required) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Section limit reached for " + formatSectionKey(key));
        }
    }

    // Purpose: Handles the resolveSectionKey operation for this feature.
    // Inputs: Question question, String requestedSection, Map<SectionKey, SmeExamPatternResponse.SectionPattern> sectionMap
    // Output: SectionKey
    private SectionKey resolveSectionKey(Question question,
                                         String requestedSection,
                                         Map<SectionKey, SmeExamPatternResponse.SectionPattern> sectionMap) {
        Long subjectId = question.getSubjectId() == null ? null : question.getSubjectId().longValue();
        if (subjectId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question subjectId missing");
        }
        String questionType = SmeQuestionTypeUtil.normalizeSmeType(question.getQuestionType());
        if (questionType == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question type missing");
        }

        String normalizedSection = normalizeSection(requestedSection);

        if (normalizedSection != null) {
            SectionKey key = new SectionKey(subjectId, normalizedSection, questionType);
            if (sectionMap.containsKey(key)) {
                return key;
            }
        }

        List<SectionKey> matches = sectionMap.keySet().stream()
                .filter(key -> key.subjectId().equals(subjectId)
                        && key.questionType().equalsIgnoreCase(questionType))
                .collect(Collectors.toList());
        if (matches.size() == 1) {
            return matches.get(0);
        }
        if (matches.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question type not allowed in pattern");
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sectionName is required for this subject");
    }

    // Purpose: Handles the toSectionMap operation for this feature.
    // Inputs: SmeExamPatternResponse pattern
    // Output: Map<SectionKey, SmeExamPatternResponse.SectionPattern>
    private Map<SectionKey, SmeExamPatternResponse.SectionPattern> toSectionMap(SmeExamPatternResponse pattern) {
        Map<SectionKey, SmeExamPatternResponse.SectionPattern> map = new LinkedHashMap<>();
        if (pattern.getSubjects() == null) {
            return map;
        }
        for (SmeExamPatternResponse.SubjectPattern subject : pattern.getSubjects()) {
            if (subject.getSubjectId() == null || subject.getSections() == null) {
                continue;
            }
            for (SmeExamPatternResponse.SectionPattern section : subject.getSections()) {
                SectionKey key = new SectionKey(
                        subject.getSubjectId(),
                        normalizeSection(section.getSectionName()),
                        SmeQuestionTypeUtil.normalizeSmeType(section.getQuestionType())
                );
                map.put(key, section);
            }
        }
        return map;
    }

    // Purpose: Handles the countBySection operation for this feature.
    // Inputs: List<SmeTestQuestion> existing
    // Output: Map<SectionKey, Long>
    private Map<SectionKey, Long> countBySection(List<SmeTestQuestion> existing) {
        Map<SectionKey, Long> counts = new HashMap<>();
        if (existing == null) {
            return counts;
        }
        for (SmeTestQuestion tq : existing) {
            if (tq.getSubjectId() == null || tq.getQuestionType() == null) {
                continue;
            }
            SectionKey key = new SectionKey(
                    tq.getSubjectId(),
                    normalizeSection(tq.getSectionName()),
                    SmeQuestionTypeUtil.normalizeSmeType(tq.getQuestionType())
            );
            counts.put(key, counts.getOrDefault(key, 0L) + 1);
        }
        return counts;
    }

    // Purpose: Handles the validateAgainstPattern operation for this feature.
    // Inputs: SmeTest test, SmeExamPatternResponse pattern, Long subjectFilter, String sectionFilter
    // Output: SmeTestValidateResponse
    private SmeTestValidateResponse validateAgainstPattern(SmeTest test,
                                                           SmeExamPatternResponse pattern,
                                                           Long subjectFilter,
                                                           String sectionFilter) {
        Map<SectionKey, SmeExamPatternResponse.SectionPattern> sectionMap = toSectionMap(pattern);
        Map<SectionKey, Long> counts = countBySection(test.getTestQuestions());

        List<String> errors = new ArrayList<>();
        for (Map.Entry<SectionKey, SmeExamPatternResponse.SectionPattern> entry : sectionMap.entrySet()) {
            SectionKey key = entry.getKey();
            if (subjectFilter != null && !subjectFilter.equals(key.subjectId())) {
                continue;
            }
            if (sectionFilter != null && !normalizeSection(sectionFilter).equals(key.sectionName())) {
                continue;
            }
            int required = entry.getValue().getQuestionCount() == null ? 0 : entry.getValue().getQuestionCount();
            long added = counts.getOrDefault(key, 0L);
            if (required != added) {
                String subjectName = resolveSubjectName(key.subjectId());
                String label = subjectName == null ? "Subject" : subjectName;
                String sectionName = key.sectionName() == null ? "" : (" " + key.sectionName());
                errors.add(label + sectionName + " " + key.questionType() + ": " + added + "/" + required + " questions");
            }
        }

        SmeTestValidateResponse response = new SmeTestValidateResponse();
        response.setValid(errors.isEmpty());
        response.setErrors(errors);
        return response;
    }

    // Purpose: Handles the buildProgress operation for this feature.
    // Inputs: SmeExamPatternResponse pattern, List<SmeTestQuestion> questions
    // Output: List<SmeTestSubjectProgressView>
    private List<SmeTestSubjectProgressView> buildProgress(SmeExamPatternResponse pattern, List<SmeTestQuestion> questions) {
        Map<SectionKey, Long> counts = countBySection(questions);
        Map<Long, String> subjectNames = pattern.getSubjects() == null
                ? Map.of()
                : pattern.getSubjects().stream()
                .filter(s -> s.getSubjectId() != null)
                .collect(Collectors.toMap(
                        SmeExamPatternResponse.SubjectPattern::getSubjectId,
                        SmeExamPatternResponse.SubjectPattern::getSubjectName,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));

        Map<Long, List<SmeTestSectionProgressView>> grouped = new LinkedHashMap<>();
        if (pattern.getSubjects() != null) {
            for (SmeExamPatternResponse.SubjectPattern subject : pattern.getSubjects()) {
                if (subject.getSubjectId() == null || subject.getSections() == null) {
                    continue;
                }
                for (SmeExamPatternResponse.SectionPattern section : subject.getSections()) {
                    SectionKey key = new SectionKey(
                            subject.getSubjectId(),
                            normalizeSection(section.getSectionName()),
                            SmeQuestionTypeUtil.normalizeSmeType(section.getQuestionType())
                    );
                    SmeTestSectionProgressView view = new SmeTestSectionProgressView();
                    view.setSectionName(section.getSectionName());
                    view.setQuestionType(section.getQuestionType());
                    view.setRequiredCount(section.getQuestionCount());
                    view.setAddedCount(Math.toIntExact(counts.getOrDefault(key, 0L)));
                    grouped.computeIfAbsent(subject.getSubjectId(), k -> new ArrayList<>()).add(view);
                }
            }
        }

        List<SmeTestSubjectProgressView> subjects = new ArrayList<>();
        for (Map.Entry<Long, List<SmeTestSectionProgressView>> entry : grouped.entrySet()) {
            SmeTestSubjectProgressView subjectView = new SmeTestSubjectProgressView();
            subjectView.setSubjectId(entry.getKey());
            subjectView.setSubjectName(subjectNames.get(entry.getKey()));
            subjectView.setSections(entry.getValue());
            subjects.add(subjectView);
        }
        return subjects;
    }

    // Purpose: Resolves the exam pattern used for admin list/detail views without letting one
    // malformed legacy SME test row break the entire admin page.
    // Inputs: SmeTest test
    // Output: SmeExamPatternResponse
    private SmeExamPatternResponse resolvePatternForView(SmeTest test) {
        if (test == null || test.getExamCode() == null || test.getExamCode().isBlank()) {
            return buildViewFallbackPattern(test);
        }

        try {
            return patternService.getPatternByExamCode(test.getExamCode());
        } catch (Exception ex) {
            return buildViewFallbackPattern(test);
        }
    }

    // Purpose: Builds a lightweight fallback pattern for admin view rendering when pattern lookup fails.
    // Inputs: SmeTest test
    // Output: SmeExamPatternResponse
    private SmeExamPatternResponse buildViewFallbackPattern(SmeTest test) {
        SmeExamPatternResponse response = new SmeExamPatternResponse();
        response.setExamCode(test == null ? null : test.getExamCode());
        response.setExamName(test == null ? null : test.getExamCode());
        response.setVersion(
                test != null && test.getPatternVersion() != null && !test.getPatternVersion().isBlank()
                        ? test.getPatternVersion()
                        : "UNKNOWN");
        response.setDurationMinutes(test == null ? null : test.getDurationMinutes());
        response.setSubjects(List.of());
        return response;
    }

    // Purpose: Handles the toView operation for this feature.
    // Inputs: SmeTest test, SmeExamPatternResponse pattern
    // Output: SmeTestView
    private SmeTestView toView(SmeTest test, SmeExamPatternResponse pattern) {
        SmeTestView view = new SmeTestView();
        view.setTestId(test.getId());
        view.setTestName(test.getTitle());
        view.setExamCode(test.getExamCode());
        view.setStatus(test.getStatus() == null ? null : test.getStatus().name());
        view.setDurationMinutes(test.getDurationMinutes());
        view.setInstructions(test.getInstructions());
        view.setPatternVersion(test.getPatternVersion());
        view.setVersion(test.getVersion());

        if (test.getStartAt() != null || test.getEndAt() != null || test.getTimezone() != null) {
            SmeTestScheduleView schedule = new SmeTestScheduleView();
            schedule.setStartAt(test.getStartAt() == null ? null : test.getStartAt().toString());
            schedule.setEndAt(test.getEndAt() == null ? null : test.getEndAt().toString());
            schedule.setTimezone(test.getTimezone());
            view.setSchedule(schedule);
        }

        List<SmeTestSubjectProgressView> subjects = buildProgress(pattern, test.getTestQuestions());
        view.setSubjects(subjects);

        List<SmeTestQuestionView> questionViews = new ArrayList<>();
        if (test.getTestQuestions() != null) {
            List<SmeTestQuestion> sorted = new ArrayList<>(test.getTestQuestions());
            sorted.sort(Comparator.comparing(SmeTestQuestion::getDisplayOrder, Comparator.nullsLast(Integer::compareTo)));
            for (SmeTestQuestion tq : sorted) {
                SmeTestQuestionView qv = new SmeTestQuestionView();
                qv.setQuestionId(tq.getQuestion() == null ? null : tq.getQuestion().getId());
                qv.setSubjectId(tq.getSubjectId());
                qv.setSubjectName(resolveSubjectName(tq.getSubjectId()));
                qv.setSectionName(tq.getSectionName());
                qv.setQuestionType(tq.getQuestionType());
                qv.setDisplayOrder(tq.getDisplayOrder());
                questionViews.add(qv);
            }
        }
        view.setQuestions(questionViews);
        return view;
    }

    // Purpose: Handles the resolveSubjectName operation for this feature.
    // Inputs: Long subjectId
    // Output: String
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

    // Purpose: Handles the normalizeSection operation for this feature.
    // Inputs: String sectionName
    // Output: String
    private String normalizeSection(String sectionName) {
        if (sectionName == null || sectionName.isBlank()) {
            return null;
        }
        return sectionName.trim().toUpperCase(Locale.ROOT);
    }

    // Purpose: Handles the formatSectionKey operation for this feature.
    // Inputs: SectionKey key
    // Output: String
    private String formatSectionKey(SectionKey key) {
        String section = key.sectionName() == null ? "" : (" " + key.sectionName());
        return "subject " + key.subjectId() + section + " " + key.questionType();
    }

    // Purpose: Handles the findCandidateQuestions operation for this feature.
    // Inputs: SmeTest test, SectionKey key, SmeSuggestRequest request
    // Output: List<Long>
    private List<Long> findCandidateQuestions(SmeTest test, SectionKey key, SmeSuggestRequest request) {
        List<Question> questions = questionRepository.findAll();
        return questions.stream()
                .filter(q -> q.getSubjectId() != null && q.getSubjectId().longValue() == key.subjectId())
                .filter(q -> test.getExamId() == null || q.getExamId() == null || q.getExamId().longValue() == test.getExamId())
                .filter(q -> matchesQuestionType(q.getQuestionType(), key.questionType()))
                .filter(q -> request == null || request.getDifficulties() == null || request.getDifficulties().isEmpty()
                        || (q.getDifficulty() != null && request.getDifficulties().stream()
                        .anyMatch(d -> d.equalsIgnoreCase(q.getDifficulty()))))
                .filter(q -> {
                    if (request == null || request.getQuestionTypes() == null || request.getQuestionTypes().isEmpty()) {
                        return true;
                    }
                    String normalized = SmeQuestionTypeUtil.normalizeSmeType(q.getQuestionType());
                    if (normalized == null) {
                        return false;
                    }
                    return request.getQuestionTypes().stream()
                            .map(SmeQuestionTypeUtil::normalizeSmeType)
                            .anyMatch(type -> type != null && type.equalsIgnoreCase(normalized));
                })
                .filter(q -> request == null || request.getSubjectIds() == null || request.getSubjectIds().isEmpty()
                        || request.getSubjectIds().contains(q.getSubjectId().longValue()))
                .filter(q -> request == null || request.getTopicIds() == null || request.getTopicIds().isEmpty()
                        || (q.getTopicId() != null && request.getTopicIds().contains(q.getTopicId().longValue())))
                .filter(q -> request == null || request.getChapterIds() == null || request.getChapterIds().isEmpty()
                        || (q.getChapterId() != null && request.getChapterIds().contains(q.getChapterId().longValue())))
                .map(Question::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    // Purpose: Handles the matchesQuestionType operation for this feature.
    // Inputs: String bankType, String smeType
    // Output: boolean
    private boolean matchesQuestionType(String bankType, String smeType) {
        String normalized = SmeQuestionTypeUtil.normalizeSmeType(bankType);
        String target = SmeQuestionTypeUtil.normalizeSmeType(smeType);
        return normalized != null && normalized.equalsIgnoreCase(target);
    }

    // Purpose: Handles the logAction operation for this feature.
    // Inputs: SmeTest test, Long adminUserId, String action, String message
    // Output: void
    private void logAction(SmeTest test, Long adminUserId, String action, String message) {
        SmeTestAuditLog log = new SmeTestAuditLog();
        log.setTest(test);
        log.setAction(action);
        log.setMessage(message);
        log.setCreatedBy(adminUserId);
        log.setCreatedAt(LocalDateTime.now());
        auditLogRepository.save(log);
    }

    // Purpose: Handles the toAuditView operation for this feature.
    // Inputs: SmeTestAuditLog log
    // Output: SmeAuditLogView
    private SmeAuditLogView toAuditView(SmeTestAuditLog log) {
        SmeAuditLogView view = new SmeAuditLogView();
        view.setId(log.getId());
        view.setAction(log.getAction());
        view.setMessage(log.getMessage());
        view.setCreatedBy(log.getCreatedBy());
        view.setCreatedAt(log.getCreatedAt() == null ? null : log.getCreatedAt().toString());
        return view;
    }

    private record SectionKey(Long subjectId, String sectionName, String questionType) {
    }
}
