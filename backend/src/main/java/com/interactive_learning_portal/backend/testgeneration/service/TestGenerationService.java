/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Contains business logic for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.interactive_learning_portal.backend.coursemanagement.entity.Chapter;
import com.interactive_learning_portal.backend.coursemanagement.entity.ExamSubjects;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.entity.Topic;
import com.interactive_learning_portal.backend.coursemanagement.repository.ExamSubjectRepository;
import com.interactive_learning_portal.backend.testgeneration.dto.TestViewResponse;
import com.interactive_learning_portal.backend.testgeneration.entity.Question;
import com.interactive_learning_portal.backend.testgeneration.entity.Test;
import com.interactive_learning_portal.backend.testgeneration.entity.TestQuestion;
import com.interactive_learning_portal.backend.testgeneration.enums.Difficulty;
import com.interactive_learning_portal.backend.testgeneration.enums.QuestionType;
import com.interactive_learning_portal.backend.testgeneration.enums.Status;
import com.interactive_learning_portal.backend.testgeneration.enums.TestType;
import com.interactive_learning_portal.backend.testgeneration.repository.QuestionRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.TestRepository;
import com.interactive_learning_portal.backend.testgeneration.util.ContentFormatUtil;

@Service
public class TestGenerationService {

    private final QuestionRepository questionRepository;
    private final TestRepository testRepository;
    private final CatalogService catalogService;
    private final JdbcTemplate jdbcTemplate;
    private final ExamSubjectRepository examSubjectRepository;

    public TestGenerationService(QuestionRepository questionRepository,
            TestRepository testRepository,
            CatalogService catalogService,
            JdbcTemplate jdbcTemplate,
            ExamSubjectRepository examSubjectRepository) {
        this.questionRepository = questionRepository;
        this.testRepository = testRepository;
        this.catalogService = catalogService;
        this.jdbcTemplate = jdbcTemplate;
        this.examSubjectRepository = examSubjectRepository;
    }

    // Purpose: Handles the createPracticeTest operation for this feature.
    // Inputs: String testName, Long examId, Long subjectId, List<Long> subjectIds, Long topicId, List<Long> topicIds, Long chapterId, List<Long> chapterIds, String subjectName, String topicName, String chapterName, Difficulty difficulty, List<Difficulty> difficulties, List<QuestionType> questionTypes, Integer questionCount, String createdRole
    // Output: Test
    public Test createPracticeTest(String testName,
            Long examId,
            Long subjectId,
            List<Long> subjectIds,
            Long topicId,
            List<Long> topicIds,
            Long chapterId,
            List<Long> chapterIds,
            String subjectName,
            String topicName,
            String chapterName,
            Difficulty difficulty,
            List<Difficulty> difficulties,
            List<QuestionType> questionTypes,
            Integer questionCount,
            String createdRole) {
        return createPracticeTest(
                testName,
                examId,
                subjectId,
                subjectIds,
                topicId,
                topicIds,
                chapterId,
                chapterIds,
                subjectName,
                topicName,
                chapterName,
                difficulty,
                difficulties,
                questionTypes,
                questionCount,
                createdRole,
                null
        );
    }

    // Purpose: Handles the createPracticeTest operation for this feature.
    // Inputs: String testName, Long examId, Long subjectId, List<Long> subjectIds, Long topicId, List<Long> topicIds, Long chapterId, List<Long> chapterIds, String subjectName, String topicName, String chapterName, Difficulty difficulty, List<Difficulty> difficulties, List<QuestionType> questionTypes, Integer questionCount, String createdRole, Long createdBy
    // Output: Test
    public Test createPracticeTest(String testName,
            Long examId,
            Long subjectId,
            List<Long> subjectIds,
            Long topicId,
            List<Long> topicIds,
            Long chapterId,
            List<Long> chapterIds,
            String subjectName,
            String topicName,
            String chapterName,
            Difficulty difficulty,
            List<Difficulty> difficulties,
            List<QuestionType> questionTypes,
            Integer questionCount,
            String createdRole,
            Long createdBy) {

        if (questionCount != null && questionCount <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionCount must be at least 1");
        }

        FilterContext filterContext = resolveFilterContext(
                subjectId, subjectIds,
                topicId, topicIds,
                chapterId, chapterIds,
                subjectName, topicName, chapterName
        );
        if (questionCount == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionCount is required");
        }
        int effectiveQuestionCount = questionCount;
        Integer effectiveDurationMinutes = null;

        List<Question> questions = findQuestionsByFilters(
                filterContext.subjectIds(),
                filterContext.topicIds(),
                filterContext.chapterIds(),
                mergeDifficulties(difficulty, difficulties),
                questionTypes,
                createdBy
        );

        if (questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No questions found");
        }

        if (effectiveQuestionCount > questions.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Requested questionCount exceeds available questions");
        }

        Collections.shuffle(questions);
        questions = questions.subList(0, effectiveQuestionCount);

        Chapter chapter = resolveChapterForTest(questions, filterContext.chapterIds());

        return buildAndSaveTest(
                testName,
                TestType.PRACTICE,
                chapter,
                questions,
                effectiveDurationMinutes,
                null,
                createdRole,
                examId,
                createdBy
        );
    }

    // Purpose: Handles the createCustomTest operation for this feature.
    // Inputs: String testName, Long examId, Long subjectId, List<Long> subjectIds, Long topicId, List<Long> topicIds, Long chapterId, List<Long> chapterIds, String subjectName, String topicName, String chapterName, Difficulty difficulty, List<Difficulty> difficulties, String createdRole
    // Output: Test
    public Test createCustomTest(String testName,
            Long examId,
            Long subjectId,
            List<Long> subjectIds,
            Long topicId,
            List<Long> topicIds,
            Long chapterId,
            List<Long> chapterIds,
            String subjectName,
            String topicName,
            String chapterName,
            Difficulty difficulty,
            List<Difficulty> difficulties,
            String createdRole) {
        return createCustomTest(
                testName,
                examId,
                subjectId,
                subjectIds,
                topicId,
                topicIds,
                chapterId,
                chapterIds,
                subjectName,
                topicName,
                chapterName,
                difficulty,
                difficulties,
                createdRole,
                null
        );
    }

    // Purpose: Handles the createCustomTest operation for this feature.
    // Inputs: String testName, Long examId, Long subjectId, List<Long> subjectIds, Long topicId, List<Long> topicIds, Long chapterId, List<Long> chapterIds, String subjectName, String topicName, String chapterName, Difficulty difficulty, List<Difficulty> difficulties, String createdRole, Long createdBy
    // Output: Test
    public Test createCustomTest(String testName,
            Long examId,
            Long subjectId,
            List<Long> subjectIds,
            Long topicId,
            List<Long> topicIds,
            Long chapterId,
            List<Long> chapterIds,
            String subjectName,
            String topicName,
            String chapterName,
            Difficulty difficulty,
            List<Difficulty> difficulties,
            String createdRole,
            Long createdBy) {
        if (examId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "examId is required for custom tests");
        }

        FilterContext filterContext = resolveFilterContext(
                subjectId, subjectIds,
                topicId, topicIds,
                chapterId, chapterIds,
                subjectName, topicName, chapterName
        );
        TestPreset preset = resolveJeeMainPreset(examId, filterContext.subjectIds());
        Integer examQuestionCount = preset == null
                ? resolveExamQuestionCountLenient(examId, filterContext.subjectIds())
                : Integer.valueOf(preset.questionCount());
        Integer examDurationMinutes = preset == null
                ? resolveExamDurationMinutesLenient(examId)
                : Integer.valueOf(preset.durationMinutes());

        if (examQuestionCount != null) {
            validateExamConstraintsForSelectedSubjects(
                    examId,
                    filterContext.subjectIds(),
                    examQuestionCount,
                    examDurationMinutes
            );
        }

        List<Question> questions = findQuestionsByFilters(
                filterContext.subjectIds(),
                filterContext.topicIds(),
                filterContext.chapterIds(),
                mergeDifficulties(difficulty, difficulties),
                null,
                createdBy
        );

        if (questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No questions found");
        }

        int resolvedQuestionCount = examQuestionCount != null ? examQuestionCount : questions.size();
        Integer resolvedDurationMinutes = examDurationMinutes;

        if (resolvedQuestionCount <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No questions found to build a custom test"
            );
        }

        if (resolvedQuestionCount > questions.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Requested questionCount exceeds available questions");
        }

        Collections.shuffle(questions);
        questions = questions.subList(0, resolvedQuestionCount);

        Chapter chapter = resolveChapterForTest(questions, filterContext.chapterIds());

        Integer totalMarksOverride = preset == null ? null : preset.totalMarks();
        return buildAndSaveTest(
                testName,
                TestType.CUSTOM,
                chapter,
                questions,
                resolvedDurationMinutes,
                totalMarksOverride,
                createdRole,
                examId,
                createdBy
        );
    }

    // Purpose: Handles the getAllTests operation for this feature.
    // Inputs: None
    // Output: List<Test>
    public List<Test> getAllTests() {
        return testRepository.findAllWithQuestions();
    }

    // Purpose: Handles the getAllTests operation for this feature.
    // Inputs: Long createdBy
    // Output: List<Test>
    public List<Test> getAllTests(Long createdBy) {
        if (createdBy == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "createdBy is required");
        }
        return testRepository.findByCreatedByWithQuestions(createdBy);
    }

    // Purpose: Handles the toTestResponses operation for this feature.
    // Inputs: List<Test> tests, boolean includeHints
    // Output: List<TestViewResponse>
    public List<TestViewResponse> toTestResponses(List<Test> tests, boolean includeHints) {
        List<Test> ordered = tests.stream()
                .sorted((a, b) -> Long.compare(
                        a.getId() == null ? Long.MAX_VALUE : a.getId(),
                        b.getId() == null ? Long.MAX_VALUE : b.getId()))
                .collect(Collectors.toList());
        return java.util.stream.IntStream.range(0, ordered.size())
                .mapToObj(i -> toTestResponse(ordered.get(i), includeHints, ordered.get(i).getId()))
                .collect(Collectors.toList());
    }

    // Purpose: Handles the toTestResponse operation for this feature.
    // Inputs: Test test, boolean includeHints
    // Output: TestViewResponse
    public TestViewResponse toTestResponse(Test test, boolean includeHints) {
        return toTestResponse(test, includeHints, test == null ? null : test.getId());
    }

    // Purpose: Handles the toCreationResponse operation for this feature.
    // Inputs: Test test
    // Output: TestViewResponse
    public TestViewResponse toCreationResponse(Test test) {
        TestViewResponse response = new TestViewResponse();
        if (test == null) {
            return response;
        }
        response.setTestId(test.getId());
        response.setTestName(test.getTitle());
        response.setTestType(test.getTestType() == null ? null : test.getTestType().name());
        response.setStatus(test.getStatus() == null ? null : test.getStatus().name());
        response.setTotalQuestions(test.getTotalQuestions());
        response.setTotalMarks(test.getTotalMarks());
        response.setDurationMinutes(test.getDurationMinutes());
        response.setChapterName(test.getChapterName());
        return response;
    }

    // Purpose: Handles the toTestResponse operation for this feature.
    // Inputs: Test test, boolean includeHints, Long testId
    // Output: TestViewResponse
    private TestViewResponse toTestResponse(Test test, boolean includeHints, Long testId) {
        TestViewResponse response = new TestViewResponse();
        response.setTestId(testId);
        response.setTestName(test.getTitle());
        response.setTestType(test.getTestType() == null ? null : test.getTestType().name());
        response.setStatus(test.getStatus() == null ? null : test.getStatus().name());
        response.setTotalQuestions(test.getTotalQuestions());
        response.setTotalMarks(test.getTotalMarks());
        response.setDurationMinutes(test.getDurationMinutes());
        response.setChapterName(test.getChapterName());
        response.setQuestions(
                test.getTestQuestions() == null ? List.of() : test.getTestQuestions().stream()
                        .map(tq -> toQuestionView(tq, includeHints))
                        .collect(Collectors.toList())
        );
        return response;
    }

    // Purpose: Handles the getTestById operation for this feature.
    // Inputs: Long testId
    // Output: Test
    public Test getTestById(Long testId) {
        return testRepository.findByIdWithQuestions(testId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found"));
    }

    // Purpose: Handles the getTestById operation for this feature.
    // Inputs: Long createdBy, Long testId
    // Output: Test
    public Test getTestByIdAndCreator(Long createdBy, Long testId) {
        if (createdBy == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "createdBy is required");
        }
        if (testId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "testId is required");
        }
        return testRepository.findByIdAndCreatedByWithQuestions(testId, createdBy)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found"));
    }

    // Purpose: Handles the getTestByName operation for this feature.
    // Inputs: String testName
    // Output: Test
    public Test getTestByName(String testName) {
        return testRepository.findByTitleIgnoreCase(testName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found"));
    }

    // Purpose: Handles the updateTestByName operation for this feature.
    // Inputs: String testName, String updatedTestName, Integer durationMinutes, Status status
    // Output: Test
    public Test updateTestByName(String testName, String updatedTestName, Integer durationMinutes, Status status) {
        Test test = getTestByName(testName);

        if (updatedTestName != null && !updatedTestName.isBlank()) {
            test.setTestName(updatedTestName.trim());
        }
        if (durationMinutes != null) {
            if (durationMinutes <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "durationMinutes must be greater than 0");
            }
            test.setDurationMinutes(durationMinutes);
        }
        if (status != null) {
            test.setStatus(status);
        }
        return testRepository.save(test);
    }

    // Purpose: Handles the updateTestById operation for this feature.
    // Inputs: Long createdBy, Long testId, String updatedTestName, Integer durationMinutes, Status status
    // Output: Test
    public Test updateTestById(Long createdBy, Long testId, String updatedTestName, Integer durationMinutes, Status status) {
        Test test = getTestByIdAndCreator(createdBy, testId);

        if (updatedTestName != null && !updatedTestName.isBlank()) {
            test.setTestName(updatedTestName.trim());
        }
        if (durationMinutes != null) {
            if (durationMinutes <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "durationMinutes must be greater than 0");
            }
            test.setDurationMinutes(durationMinutes);
        }
        if (status != null) {
            test.setStatus(status);
        }
        return testRepository.save(test);
    }

    @Transactional
    // Purpose: Handles the deleteTestByName operation for this feature.
    // Inputs: String testName
    // Output: void
    public void deleteTestByName(String testName) {
        Test test = getTestByName(testName);
        deleteTestWithDependencies(test);
    }

    @Transactional
    // Purpose: Handles the deleteTestById operation for this feature.
    // Inputs: Long createdBy, Long testId
    // Output: void
    public void deleteTestById(Long createdBy, Long testId) {
        deleteTestWithDependencies(getTestByIdAndCreator(createdBy, testId));
    }

    // Purpose: Handles the addQuestionsToTestById operation for this feature.
    // Inputs: Long createdBy, Long testId, List<Long> questionIds
    // Output: Test
    public Test addQuestionsToTestById(Long createdBy, Long testId, List<Long> questionIds) {
        if (questionIds == null || questionIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionIds cannot be empty");
        }

        Test test = getTestByIdAndCreator(createdBy, testId);
        List<Long> normalized = questionIds.stream()
                .filter(id -> id != null && id > 0)
                .distinct()
                .collect(Collectors.toList());
        if (normalized.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionIds cannot be empty");
        }

        List<Question> questions = questionRepository.findByIdIn(normalized);
        if (questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No matching questions found");
        }

        List<TestQuestion> existing = test.getTestQuestions() == null
                ? new ArrayList<>()
                : new ArrayList<>(test.getTestQuestions());
        int nextDisplayOrder = existing.size() + 1;

        for (Question question : questions) {
            boolean alreadyExists = existing.stream()
                    .anyMatch(tq -> tq.getQuestion() != null
                            && tq.getQuestion().getId() != null
                            && tq.getQuestion().getId().equals(question.getId()));
            if (alreadyExists) {
                continue;
            }
            TestQuestion tq = new TestQuestion();
            tq.setTest(test);
            tq.setQuestion(question);
            tq.setMarks(question.getMarks() != null ? question.getMarks() : 1);
            tq.setDisplayOrder(nextDisplayOrder++);
            existing.add(tq);
        }

        if (existing.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No questions available to add");
        }

        test.setTestQuestions(existing);
        test.setTotalQuestions(existing.size());
        int totalMarks = existing.stream()
                .mapToInt(tq -> tq.getMarks() != null ? tq.getMarks() : 1)
                .sum();
        test.setTotalMarks(totalMarks);
        return testRepository.save(test);
    }

    // Purpose: Handles the addQuestionsToTestByName operation for this feature.
    // Inputs: String testName, List<Long> questionIds
    // Output: Test
    public Test addQuestionsToTestByName(String testName, List<Long> questionIds) {
        if (questionIds == null || questionIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionIds cannot be empty");
        }

        Test test = getTestByName(testName);
        List<Long> normalized = questionIds.stream()
                .filter(id -> id != null && id > 0)
                .distinct()
                .collect(Collectors.toList());
        if (normalized.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionIds cannot be empty");
        }

        List<Question> questions = questionRepository.findByIdIn(normalized);
        if (questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No matching questions found");
        }

        List<TestQuestion> existing = test.getTestQuestions() == null
                ? new ArrayList<>()
                : new ArrayList<>(test.getTestQuestions());
        int nextDisplayOrder = existing.size() + 1;

        for (Question question : questions) {
            boolean alreadyExists = existing.stream()
                    .anyMatch(tq -> tq.getQuestion() != null
                            && tq.getQuestion().getId() != null
                            && tq.getQuestion().getId().equals(question.getId()));
            if (alreadyExists) {
                continue;
            }
            TestQuestion tq = new TestQuestion();
            tq.setTest(test);
            tq.setQuestion(question);
            tq.setMarks(question.getMarks() != null ? question.getMarks() : 1);
            tq.setDisplayOrder(nextDisplayOrder++);
            existing.add(tq);
        }

        if (existing.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No questions available to add");
        }

        test.setTestQuestions(existing);
        test.setTotalQuestions(existing.size());
        int totalMarks = existing.stream()
                .mapToInt(tq -> tq.getMarks() != null ? tq.getMarks() : 1)
                .sum();
        test.setTotalMarks(totalMarks);
        return testRepository.save(test);
    }

    // Purpose: Handles the buildAndSaveTest operation for this feature.
    // Inputs: String testName, TestType testType, Chapter chapter, List<Question> questions, Integer durationMinutes, String createdRole, Long examId, Long createdBy
    // Output: Test
    private Test buildAndSaveTest(String testName,
            TestType testType,
            Chapter chapter,
            List<Question> questions,
            Integer durationMinutes,
            Integer totalMarksOverride,
            String createdRole,
            Long examId,
            Long createdBy) {

        Test test = new Test();
        test.setTestName(testName);
        test.setTestType(testType);
        test.setStatus(Status.PUBLISHED);
        test.setCreatedAt(LocalDateTime.now());
        test.setDurationMinutes(durationMinutes);
        test.setChapterId(chapter.getId());
        test.setChapterName(chapter.getName());
        test.setCourseId(questions.isEmpty() || questions.get(0).getCourseId() == null
                ? 1L
                : questions.get(0).getCourseId().longValue());
        Long resolvedExamId = resolveExamId(examId, questions);
        test.setExamId(resolvedExamId);
        attachTestSubjectMapping(test, resolvedExamId, questions);
        test.setCreatedBy(createdBy != null ? createdBy : 1L);
        test.setCreatedRole(createdRole == null || createdRole.isBlank() ? "STUDENT" : createdRole);
        test.setTotalQuestions(questions.size());

        List<TestQuestion> testQuestions = questions.stream()
                .map(q -> {
                    TestQuestion tq = new TestQuestion();
                    tq.setQuestion(q);
                    tq.setTest(test);
                    tq.setMarks(q.getMarks() != null ? q.getMarks() : 1);
                    return tq;
                })
                .collect(Collectors.toList());

        int totalMarks = totalMarksOverride != null
                ? totalMarksOverride
                : questions.stream()
                        .mapToInt(q -> q.getMarks() != null ? q.getMarks() : 1)
                        .sum();

        test.setTotalMarks(totalMarks);
        test.setTestQuestions(testQuestions);

        return testRepository.save(test);
    }

    // Purpose: Attaches the subject mapping to the test when all questions belong to one subject.
    // Inputs: Test test, Long examId, List<Question> questions
    // Output: void
    private void attachTestSubjectMapping(Test test, Long examId, List<Question> questions) {
        if (test == null || examId == null || questions == null || questions.isEmpty()) {
            return;
        }

        Set<Long> subjectIds = questions.stream()
                .map(Question::getSubjectId)
                .filter(Objects::nonNull)
                .map(Integer::longValue)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        if (subjectIds.size() != 1) {
            return;
        }

        Long subjectId = subjectIds.iterator().next();
        ExamSubjects mapping = examSubjectRepository.findByExamIdAndSubjectId(examId, subjectId).orElse(null);
        if (mapping != null) {
            test.setExamSubjectMapping(mapping);
        }
    }

    // Purpose: Handles the toQuestionView operation for this feature.
    // Inputs: TestQuestion testQuestion, boolean includeHints
    // Output: TestViewResponse.QuestionView
    private TestViewResponse.QuestionView toQuestionView(TestQuestion testQuestion, boolean includeHints) {
        TestViewResponse.QuestionView view = new TestViewResponse.QuestionView();
        Question question = testQuestion.getQuestion();
        if (question == null) {
            return view;
        }
        view.setQuestionId(question.getId());
        view.setQuestionText(question.getQuestionText());
        view.setContentFormat(ContentFormatUtil.infer(question.getQuestionText()).name());
        view.setDifficulty(question.getDifficulty());
        view.setQuestionType(question.getQuestionType());
        view.setMarks(question.getMarks());
        view.setNumericalMin(question.getNumericalMin());
        view.setNumericalMax(question.getNumericalMax());
        view.setHint(includeHints ? question.getHint() : null);
        view.setOptions(
                question.getOptions() == null ? List.<TestViewResponse.QuestionView.OptionView>of()
                        : question.getOptions().stream().map(qo -> {
                            TestViewResponse.QuestionView.OptionView optionView = new TestViewResponse.QuestionView.OptionView();
                            optionView.setOptionId(qo.getId());
                            optionView.setOptionText(qo.getOptionText());
                            return optionView;
                        }).collect(Collectors.toList())
        );
        return view;
    }

    // Purpose: Handles the validateExamConstraints operation for this feature.
    // Inputs: String examCode, String subjectName, Integer questionCount, Integer durationMinutes
    // Output: void
    private void validateExamConstraints(String examCode,
                                         String subjectName,
                                         Integer questionCount,
                                         Integer durationMinutes) {
        if (examCode == null || examCode.isBlank()) {
            return;
        }
        if (subjectName == null || subjectName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "subjectName is required for exam validation");
        }

        Long examId = resolveExamIdByCodeStrict(examCode);
        Long subjectId = resolveSubjectIdByName(subjectName);

        Integer maxQuestions = jdbcTemplate.query(
                "SELECT max_questions FROM exam_subject_limits WHERE exam_id = ? AND subject_id = ?",
                rs -> rs.next() ? rs.getInt("max_questions") : null,
                examId,
                subjectId
        );
        if (maxQuestions != null && maxQuestions > 0 && questionCount != null && questionCount > maxQuestions) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "questionCount must be <= " + maxQuestions + " for " + subjectName + " in " + examCode
            );
        }

        Integer examDuration = jdbcTemplate.query(
                "SELECT duration_minutes FROM exam_patterns WHERE exam_id = ? ORDER BY id LIMIT 1",
                rs -> rs.next() ? rs.getInt("duration_minutes") : null,
                examId
        );
        if (durationMinutes != null && examDuration != null && examDuration > 0 && durationMinutes > examDuration) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "durationMinutes must be <= exam duration " + examDuration + " for " + examCode
            );
        }
    }

    // Purpose: Handles the normalizeSubject operation for this feature.
    // Inputs: String subjectName
    // Output: String
    private String normalizeSubject(String subjectName) {
        String normalized = subjectName.trim().toUpperCase(Locale.ROOT);
        if (normalized.equals("MATHS") || normalized.equals("MATH")) {
            return "MATHEMATICS";
        }
        return normalized;
    }

    // Purpose: Handles the resolveFilterContext operation for this feature.
    // Inputs: Long subjectId, List<Long> subjectIds, Long topicId, List<Long> topicIds, Long chapterId, List<Long> chapterIds, String subjectName, String topicName, String chapterName
    // Output: FilterContext
    private FilterContext resolveFilterContext(Long subjectId,
                                               List<Long> subjectIds,
                                               Long topicId,
                                               List<Long> topicIds,
                                               Long chapterId,
                                               List<Long> chapterIds,
                                               String subjectName,
                                               String topicName,
                                               String chapterName) {
        Set<Long> resolvedSubjectIds = mergeIds(subjectId, subjectIds);
        Set<Long> resolvedTopicIds = mergeIds(topicId, topicIds);
        Set<Long> resolvedChapterIds = mergeIds(chapterId, chapterIds);

        // If any explicit IDs were provided, fill missing IDs based on the provided ones.
        if (!resolvedSubjectIds.isEmpty() || !resolvedTopicIds.isEmpty() || !resolvedChapterIds.isEmpty()) {
            if (resolvedSubjectIds.isEmpty()) {
                if (!resolvedTopicIds.isEmpty()) {
                    resolvedSubjectIds.addAll(resolveSubjectIdsForTopics(resolvedTopicIds));
                } else if (!resolvedChapterIds.isEmpty()) {
                    resolvedTopicIds.addAll(resolveTopicIdsForChapters(resolvedChapterIds));
                    resolvedSubjectIds.addAll(resolveSubjectIdsForTopics(resolvedTopicIds));
                }
            }

            if (resolvedTopicIds.isEmpty() && !resolvedSubjectIds.isEmpty()) {
                resolvedTopicIds.addAll(resolveTopicIdsForSubjects(resolvedSubjectIds));
            }

            if (resolvedChapterIds.isEmpty() && !resolvedTopicIds.isEmpty()) {
                resolvedChapterIds.addAll(resolveChapterIdsForTopics(resolvedTopicIds));
            } else if (resolvedChapterIds.isEmpty() && !resolvedSubjectIds.isEmpty()) {
                resolvedTopicIds.addAll(resolveTopicIdsForSubjects(resolvedSubjectIds));
                resolvedChapterIds.addAll(resolveChapterIdsForTopics(resolvedTopicIds));
            }

            if (resolvedSubjectIds.isEmpty() || resolvedTopicIds.isEmpty() || resolvedChapterIds.isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Provide subjectId, subjectId+topicId, or subjectId+topicId+chapterId"
                );
            }
            return new FilterContext(resolvedSubjectIds, resolvedTopicIds, resolvedChapterIds);
        }

        // No IDs provided; resolve based on supplied names.
        if (subjectName == null || subjectName.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Provide subjectId/topicId/chapterId or subjectName/topicName/chapterName"
            );
        }

        Subject resolvedSubject = catalogService.resolveSubjectByName(subjectName.trim());
        resolvedSubjectIds.add(resolvedSubject.getId());

        if (topicName == null || topicName.isBlank()) {
            List<Topic> topics = catalogService.getTopicsBySubjectName(resolvedSubject.getName());
            for (Topic topic : topics) {
                resolvedTopicIds.add(topic.getId());
                List<Chapter> chapters = catalogService.getChaptersBySubjectAndTopicName(resolvedSubject.getName(), topic.getName());
                for (Chapter chapter : chapters) {
                    resolvedChapterIds.add(chapter.getId());
                }
            }

            if (resolvedTopicIds.isEmpty() || resolvedChapterIds.isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No topics/chapters found for subject " + resolvedSubject.getName()
                );
            }

            return new FilterContext(resolvedSubjectIds, resolvedTopicIds, resolvedChapterIds);
        }

        List<Topic> topics = catalogService.getTopicsBySubjectName(resolvedSubject.getName());
        Topic matchedTopic = topics.stream()
                .filter(t -> t.getName() != null && t.getName().equalsIgnoreCase(topicName.trim()))
                .findFirst()
                .orElseGet(() -> topics.isEmpty() ? null : topics.get(0));

        if (matchedTopic == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No matching topic found for '" + topicName + "' in subject " + resolvedSubject.getName()
            );
        }

        resolvedTopicIds.add(matchedTopic.getId());

        if (chapterName == null || chapterName.isBlank()) {
            List<Chapter> chapters = catalogService.getChaptersBySubjectAndTopicName(resolvedSubject.getName(), matchedTopic.getName());
            for (Chapter chapter : chapters) {
                resolvedChapterIds.add(chapter.getId());
            }

            if (resolvedChapterIds.isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No chapters found for topic " + matchedTopic.getName() + " in subject " + resolvedSubject.getName()
                );
            }

            return new FilterContext(resolvedSubjectIds, resolvedTopicIds, resolvedChapterIds);
        }

        CatalogService.CatalogContext catalog = catalogService.resolveCatalogContext(
                null, null, null, subjectName, topicName, chapterName
        );
        resolvedTopicIds.add(catalog.topicId());
        resolvedChapterIds.add(catalog.chapterId());

        return new FilterContext(resolvedSubjectIds, resolvedTopicIds, resolvedChapterIds);
    }

    // Purpose: Handles the resolveTopicIdsForSubjects operation for this feature.
    // Inputs: Set<Long> subjectIds
    // Output: Set<Long>
    private Set<Long> resolveTopicIdsForSubjects(Set<Long> subjectIds) {
        Set<Long> topicIds = new LinkedHashSet<>();
        for (Long subjectId : subjectIds) {
            if (subjectId == null) {
                continue;
            }
            topicIds.addAll(jdbcTemplate.query(
                    "SELECT id FROM topics WHERE subject_id = ?",
                    (rs, rowNum) -> rs.getLong("id"),
                    subjectId
            ));
        }
        return topicIds;
    }

    // Purpose: Handles the resolveChapterIdsForTopics operation for this feature.
    // Inputs: Set<Long> topicIds
    // Output: Set<Long>
    private Set<Long> resolveChapterIdsForTopics(Set<Long> topicIds) {
        Set<Long> chapterIds = new LinkedHashSet<>();
        for (Long topicId : topicIds) {
            if (topicId == null) {
                continue;
            }
            chapterIds.addAll(jdbcTemplate.query(
                    "SELECT id FROM chapters WHERE topic_id = ?",
                    (rs, rowNum) -> rs.getLong("id"),
                    topicId
            ));
        }
        return chapterIds;
    }

    // Purpose: Handles the resolveSubjectIdsForTopics operation for this feature.
    // Inputs: Set<Long> topicIds
    // Output: Set<Long>
    private Set<Long> resolveSubjectIdsForTopics(Set<Long> topicIds) {
        Set<Long> subjectIds = new LinkedHashSet<>();
        for (Long topicId : topicIds) {
            if (topicId == null) {
                continue;
            }
            Long subjectId = jdbcTemplate.query(
                    "SELECT subject_id FROM topics WHERE id = ?",
                    rs -> rs.next() ? rs.getLong("subject_id") : null,
                    topicId
            );
            if (subjectId != null) {
                subjectIds.add(subjectId);
            }
        }
        return subjectIds;
    }

    // Purpose: Handles the resolveTopicIdsForChapters operation for this feature.
    // Inputs: Set<Long> chapterIds
    // Output: Set<Long>
    private Set<Long> resolveTopicIdsForChapters(Set<Long> chapterIds) {
        Set<Long> topicIds = new LinkedHashSet<>();
        for (Long chapterId : chapterIds) {
            if (chapterId == null) {
                continue;
            }
            Long topicId = jdbcTemplate.query(
                    "SELECT topic_id FROM chapters WHERE id = ?",
                    rs -> rs.next() ? rs.getLong("topic_id") : null,
                    chapterId
            );
            if (topicId != null) {
                topicIds.add(topicId);
            }
        }
        return topicIds;
    }

    // Purpose: Handles the resolveExamQuestionCountLenient operation for this feature.
    // Inputs: Long examId, Set<Long> subjectIds
    // Output: Integer
    private Integer resolveExamQuestionCountLenient(Long examId, Set<Long> subjectIds) {
        if (examId == null || subjectIds == null || subjectIds.isEmpty()) {
            return null;
        }
        int total = 0;
        for (Long subjectId : subjectIds) {
            if (subjectId == null) {
                continue;
            }
            Integer maxQuestions = jdbcTemplate.query(
                    "SELECT max_questions FROM exam_subject_limits WHERE exam_id = ? AND subject_id = ?",
                    rs -> rs.next() ? rs.getInt("max_questions") : null,
                    examId,
                    subjectId
            );
            if (maxQuestions != null && maxQuestions > 0) {
                total += maxQuestions;
            }
        }
        return total > 0 ? total : null;
    }

    // Purpose: Handles the resolveExamDurationMinutesLenient operation for this feature.
    // Inputs: Long examId
    // Output: Integer
    private Integer resolveExamDurationMinutesLenient(Long examId) {
        if (examId == null) {
            return null;
        }
        Integer examDuration = jdbcTemplate.query(
                "SELECT duration_minutes FROM exam_patterns WHERE exam_id = ? ORDER BY id LIMIT 1",
                rs -> rs.next() ? rs.getInt("duration_minutes") : null,
                examId
        );
        return (examDuration != null && examDuration > 0) ? examDuration : null;
    }

    // Purpose: Handles the validateExamConstraintsForSelectedSubjects operation for this feature.
    // Inputs: Long examId, Set<Long> subjectIds, Integer questionCount, Integer durationMinutes
    // Output: void
    private void validateExamConstraintsForSelectedSubjects(Long examId,
                                                            Set<Long> subjectIds,
                                                            Integer questionCount,
                                                            Integer durationMinutes) {
        if (examId == null || subjectIds == null || subjectIds.isEmpty()) {
            return;
        }
        if (subjectIds.size() == 1) {
            Long subjectId = subjectIds.iterator().next();
            validateExamConstraints(examId, subjectId, questionCount, durationMinutes);
            return;
        }

        Integer examDuration = jdbcTemplate.query(
                "SELECT duration_minutes FROM exam_patterns WHERE exam_id = ? ORDER BY id LIMIT 1",
                rs -> rs.next() ? rs.getInt("duration_minutes") : null,
                examId
        );
        if (durationMinutes != null && examDuration != null && examDuration > 0 && durationMinutes > examDuration) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "durationMinutes must be <= exam duration " + examDuration + " for exam " + examId
            );
        }
        int totalSubjectMaxQuestions = subjectIds.stream()
                .mapToInt(subjectId -> Objects.requireNonNullElse(
                        jdbcTemplate.query(
                                "SELECT max_questions FROM exam_subject_limits WHERE exam_id = ? AND subject_id = ?",
                                rs -> rs.next() ? rs.getInt("max_questions") : null,
                                examId,
                                subjectId
                        ),
                        0
                ))
                .sum();
        if (totalSubjectMaxQuestions > 0 && questionCount != null && questionCount > totalSubjectMaxQuestions) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "questionCount must be <= " + totalSubjectMaxQuestions + " for selected subjects in exam " + examId
            );
        }
    }

    // Purpose: Handles the validateExamConstraints operation for this feature.
    // Inputs: Long examId, Long subjectId, Integer questionCount, Integer durationMinutes
    // Output: void
    private void validateExamConstraints(Long examId,
                                         Long subjectId,
                                         Integer questionCount,
                                         Integer durationMinutes) {
        if (examId == null || subjectId == null) {
            return;
        }

        String subjectName = subjectNameById(subjectId);
        String subjectLabel = (subjectName == null || subjectName.isBlank())
                ? "subjectId " + subjectId
                : subjectName;

        Integer maxQuestions = jdbcTemplate.query(
                "SELECT max_questions FROM exam_subject_limits WHERE exam_id = ? AND subject_id = ?",
                rs -> rs.next() ? rs.getInt("max_questions") : null,
                examId,
                subjectId
        );
        if (maxQuestions != null && maxQuestions > 0 && questionCount != null && questionCount > maxQuestions) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "questionCount must be <= " + maxQuestions + " for " + subjectLabel + " in exam " + examId
            );
        }

        Integer examDuration = jdbcTemplate.query(
                "SELECT duration_minutes FROM exam_patterns WHERE exam_id = ? ORDER BY id LIMIT 1",
                rs -> rs.next() ? rs.getInt("duration_minutes") : null,
                examId
        );
        if (durationMinutes != null && examDuration != null && examDuration > 0 && durationMinutes > examDuration) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "durationMinutes must be <= exam duration " + examDuration + " for exam " + examId
            );
        }
    }

    // Purpose: Handles the validateExamConstraints operation for this feature.
    // Inputs: Long examId, String subjectName, Integer questionCount, Integer durationMinutes
    // Output: void
    private void validateExamConstraints(Long examId,
                                         String subjectName,
                                         Integer questionCount,
                                         Integer durationMinutes) {
        if (examId == null) {
            return;
        }
        if (subjectName == null || subjectName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "subjectName is required for exam validation");
        }

        Long subjectId = resolveSubjectIdByName(subjectName);

        Integer maxQuestions = jdbcTemplate.query(
                "SELECT max_questions FROM exam_subject_limits WHERE exam_id = ? AND subject_id = ?",
                rs -> rs.next() ? rs.getInt("max_questions") : null,
                examId,
                subjectId
        );
        if (maxQuestions != null && maxQuestions > 0 && questionCount != null && questionCount > maxQuestions) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "questionCount must be <= " + maxQuestions + " for " + subjectName + " in exam " + examId
            );
        }

        Integer examDuration = jdbcTemplate.query(
                "SELECT duration_minutes FROM exam_patterns WHERE exam_id = ? ORDER BY id LIMIT 1",
                rs -> rs.next() ? rs.getInt("duration_minutes") : null,
                examId
        );
        if (durationMinutes != null && examDuration != null && examDuration > 0 && durationMinutes > examDuration) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "durationMinutes must be <= exam duration " + examDuration + " for exam " + examId
            );
        }
    }

    // Purpose: Handles the resolveExamQuestionCount operation for this feature.
    // Inputs: String examCode, Set<Long> subjectIds
    // Output: int
    private int resolveExamQuestionCount(String examCode, Set<Long> subjectIds) {
        if (examCode == null || examCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "examCode is required");
        }
        if (subjectIds == null || subjectIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "subjectId is required");
        }
        Long examId = resolveExamIdByCodeStrict(examCode);
        int total = 0;
        for (Long subjectId : subjectIds) {
            if (subjectId == null) {
                continue;
            }
            Integer maxQuestions = jdbcTemplate.query(
                    "SELECT max_questions FROM exam_subject_limits WHERE exam_id = ? AND subject_id = ?",
                    rs -> rs.next() ? rs.getInt("max_questions") : null,
                    examId,
                    subjectId
            );
            if (maxQuestions != null && maxQuestions > 0) {
                total += maxQuestions;
            }
        }
        if (total <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to resolve exam question count for " + examCode
            );
        }
        return total;
    }

    // Purpose: Handles the resolveExamDurationMinutes operation for this feature.
    // Inputs: String examCode
    // Output: int
    private int resolveExamDurationMinutes(String examCode) {
        Long examId = resolveExamIdByCodeStrict(examCode);
        Integer examDuration = jdbcTemplate.query(
                "SELECT duration_minutes FROM exam_patterns WHERE exam_id = ? ORDER BY id LIMIT 1",
                rs -> rs.next() ? rs.getInt("duration_minutes") : null,
                examId
        );
        if (examDuration == null || examDuration <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to resolve exam duration for " + examCode
            );
        }
        return examDuration;
    }

    // Purpose: Handles the resolveExamQuestionCountLenient operation for this feature.
    // Inputs: String examCode, Set<Long> subjectIds
    // Output: Integer
    private Integer resolveExamQuestionCountLenient(String examCode, Set<Long> subjectIds) {
        if (examCode == null || examCode.isBlank() || subjectIds == null || subjectIds.isEmpty()) {
            return null;
        }
        Long examId = resolveExamIdByCodeLenient(examCode);
        if (examId == null) {
            return null;
        }
        int total = 0;
        for (Long subjectId : subjectIds) {
            if (subjectId == null) {
                continue;
            }
            Integer maxQuestions = jdbcTemplate.query(
                    "SELECT max_questions FROM exam_subject_limits WHERE exam_id = ? AND subject_id = ?",
                    rs -> rs.next() ? rs.getInt("max_questions") : null,
                    examId,
                    subjectId
            );
            if (maxQuestions != null && maxQuestions > 0) {
                total += maxQuestions;
            }
        }
        return total > 0 ? total : null;
    }

    // Purpose: Handles the resolveExamDurationMinutesLenient operation for this feature.
    // Inputs: String examCode
    // Output: Integer
    private Integer resolveExamDurationMinutesLenient(String examCode) {
        if (examCode == null || examCode.isBlank()) {
            return null;
        }
        Long examId = resolveExamIdByCodeLenient(examCode);
        if (examId == null) {
            return null;
        }
        Integer examDuration = jdbcTemplate.query(
                "SELECT duration_minutes FROM exam_patterns WHERE exam_id = ? ORDER BY id LIMIT 1",
                rs -> rs.next() ? rs.getInt("duration_minutes") : null,
                examId
        );
        return (examDuration != null && examDuration > 0) ? examDuration : null;
    }

    // Purpose: Resolves the hard-coded JEE Main preset when the selected exam and subject match it.
    // Inputs: Long examId, Set<Long> subjectIds
    // Output: TestPreset
    private TestPreset resolveJeeMainPreset(Long examId, Set<Long> subjectIds) {
        if (examId == null || subjectIds == null || subjectIds.size() != 1) {
            return null;
        }
        String examName = jdbcTemplate.query(
                "SELECT name FROM exams WHERE id = ?",
                rs -> rs.next() ? rs.getString("name") : null,
                examId
        );
        if (examName == null) {
            return null;
        }
        String normalizedExam = normalizeExamToken(examName);
        if (!normalizedExam.equals("JEEMAINS") && !normalizedExam.equals("JEEMAIN")) {
            return null;
        }

        return new TestPreset(25, 100, 60);
    }

    // Purpose: Handles the findQuestionsByFilters operation for this feature.
    // Inputs: Set<Long> subjectIds, Set<Long> topicIds, Set<Long> chapterIds, Set<String> difficulties, List<QuestionType> questionTypes, Long createdBy
    // Output: List<Question>
    private List<Question> findQuestionsByFilters(Set<Long> subjectIds,
                                                  Set<Long> topicIds,
                                                  Set<Long> chapterIds,
                                                  Set<String> difficulties,
                                                  List<QuestionType> questionTypes,
                                                  Long createdBy) {
        List<Long> questionIds = findQuestionIdsByFilters(
                subjectIds,
                topicIds,
                chapterIds,
                difficulties,
                questionTypes,
                createdBy
        );
        if (questionIds.isEmpty()) {
            return List.of();
        }

        List<Question> questions = questionRepository.findByIdIn(questionIds);
        java.util.Map<Long, Question> byId = questions.stream()
                .filter(q -> q.getId() != null)
                .collect(Collectors.toMap(Question::getId, q -> q, (left, right) -> left));
        return questionIds.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    // Purpose: Handles the findQuestionIdsByFilters operation for this feature.
    // Inputs: Set<Long> subjectIds, Set<Long> topicIds, Set<Long> chapterIds, Set<String> difficulties, List<QuestionType> questionTypes, Long createdBy
    // Output: List<Long>
    private List<Long> findQuestionIdsByFilters(Set<Long> subjectIds,
                                                Set<Long> topicIds,
                                                Set<Long> chapterIds,
                                                Set<String> difficulties,
                                                List<QuestionType> questionTypes,
                                                Long createdBy) {
        Set<String> questionTypeNames = new LinkedHashSet<>(expandQuestionTypeFilters(questionTypes));
        StringBuilder sql = new StringBuilder("SELECT q.id FROM questions q ");
        sql.append("JOIN exam_subject_mapping esm ON esm.id = q.exam_subject_mapping_id ");
        sql.append("WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (createdBy != null) {
            sql.append(" AND q.created_by = ?");
            params.add(createdBy);
        }
        appendInClause(sql, params, "esm.subject_id", subjectIds);
        appendInClause(sql, params, "q.topic_id", topicIds);
        appendInClause(sql, params, "q.chapter_id", chapterIds);
        appendStringInClause(sql, params, "q.difficulty", difficulties);
        appendStringInClause(sql, params, "q.question_type", questionTypeNames);
        sql.append(" ORDER BY q.id");

        return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> rs.getLong("id"), params.toArray());
    }

    // Purpose: Handles the appendInClause operation for this feature.
    // Inputs: StringBuilder sql, List<Object> params, String column, Set<Long> values
    // Output: void
    private void appendInClause(StringBuilder sql, List<Object> params, String column, Set<Long> values) {
        if (values == null || values.isEmpty()) {
            return;
        }
        sql.append(" AND ").append(column).append(" IN (");
        String placeholders = values.stream().map(value -> "?").collect(Collectors.joining(","));
        sql.append(placeholders).append(")");
        params.addAll(values);
    }

    // Purpose: Handles the appendStringInClause operation for this feature.
    // Inputs: StringBuilder sql, List<Object> params, String column, Set<String> values
    // Output: void
    private void appendStringInClause(StringBuilder sql, List<Object> params, String column, Set<String> values) {
        if (values == null || values.isEmpty()) {
            return;
        }
        sql.append(" AND ").append(column).append(" IN (");
        String placeholders = values.stream().map(value -> "?").collect(Collectors.joining(","));
        sql.append(placeholders).append(")");
        params.addAll(values);
    }

    // Purpose: Handles the normalizeQuestionTypes operation for this feature.
    // Inputs: List<QuestionType> questionTypes
    // Output: List<String>
    private List<String> normalizeQuestionTypes(List<QuestionType> questionTypes) {
        if (questionTypes == null) {
            return List.of();
        }
        return questionTypes.stream()
                .filter(Objects::nonNull)
                .map(Enum::name)
                .distinct()
                .collect(Collectors.toList());
    }

    // Purpose: Handles the expandQuestionTypeFilters operation for this feature.
    // Inputs: List<QuestionType> questionTypes
    // Output: List<String>
    private List<String> expandQuestionTypeFilters(List<QuestionType> questionTypes) {
        List<String> normalized = normalizeQuestionTypes(questionTypes);
        if (normalized.isEmpty()) {
            return List.of();
        }

        Set<String> expanded = new LinkedHashSet<>();
        for (String type : normalized) {
            if (type == null) {
                continue;
            }
            switch (type.toUpperCase(Locale.ROOT)) {
                case "MCQ" -> expanded.add("MCQ");
                case "MSQ" -> {
                    expanded.add("MSQ");
                    expanded.add("MULTI_SELECT");
                    expanded.add("MULTI_CORRECT");
                }
                case "NUMERICAL" -> {
                    expanded.add("NUMERICAL");
                    expanded.add("NAT");
                }
                case "BOOLEAN" -> expanded.add("BOOLEAN");
                case "SUBJECTIVE" -> expanded.add("SUBJECTIVE");
                default -> expanded.add(type.toUpperCase(Locale.ROOT));
            }
        }
        return new ArrayList<>(expanded);
    }

    // Purpose: Handles the mergeIds operation for this feature.
    // Inputs: Long singleId, List<Long> ids
    // Output: Set<Long>
    private Set<Long> mergeIds(Long singleId, List<Long> ids) {
        Set<Long> merged = new LinkedHashSet<>();
        if (ids != null) {
            ids.stream()
                    .filter(Objects::nonNull)
                    .filter(id -> id > 0)
                    .forEach(merged::add);
        }
        if (singleId != null && singleId > 0) {
            merged.add(singleId);
        }
        return merged;
    }

    // Purpose: Handles the mergeDifficulties operation for this feature.
    // Inputs: Difficulty difficulty, List<Difficulty> difficulties
    // Output: Set<String>
    private Set<String> mergeDifficulties(Difficulty difficulty, List<Difficulty> difficulties) {
        Set<String> merged = new LinkedHashSet<>();
        if (difficulties != null) {
            difficulties.stream()
                    .filter(Objects::nonNull)
                    .map(Enum::name)
                    .forEach(merged::add);
        }
        if (difficulty != null) {
            merged.add(difficulty.name());
        }
        return merged;
    }

    // Purpose: Handles the validateExamConstraintsForSelectedSubjects operation for this feature.
    // Inputs: String examCode, Set<Long> subjectIds, Integer questionCount, Integer durationMinutes
    // Output: void
    private void validateExamConstraintsForSelectedSubjects(String examCode,
                                                            Set<Long> subjectIds,
                                                            Integer questionCount,
                                                            Integer durationMinutes) {
        if (examCode == null || examCode.isBlank() || subjectIds == null || subjectIds.isEmpty()) {
            return;
        }
        if (subjectIds.size() == 1) {
            Long subjectId = subjectIds.iterator().next();
            String subjectName = jdbcTemplate.query(
                    "SELECT name FROM subjects WHERE id = ?",
                    rs -> rs.next() ? rs.getString("name") : null,
                    subjectId
            );
            validateExamConstraints(examCode, subjectName, questionCount, durationMinutes);
            return;
        }

        Long examId = resolveExamIdByCodeStrict(examCode);
        Integer examDuration = jdbcTemplate.query(
                "SELECT duration_minutes FROM exam_patterns WHERE exam_id = ? ORDER BY id LIMIT 1",
                rs -> rs.next() ? rs.getInt("duration_minutes") : null,
                examId
        );
        if (durationMinutes != null && examDuration != null && examDuration > 0 && durationMinutes > examDuration) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "durationMinutes must be <= exam duration " + examDuration + " for " + examCode
            );
        }
        int totalSubjectMaxQuestions = subjectIds.stream()
                .mapToInt(subjectId -> Objects.requireNonNullElse(
                        jdbcTemplate.query(
                                "SELECT max_questions FROM exam_subject_limits WHERE exam_id = ? AND subject_id = ?",
                                rs -> rs.next() ? rs.getInt("max_questions") : null,
                                examId,
                                subjectId
                        ),
                        0
                ))
                .sum();
        if (totalSubjectMaxQuestions > 0 && questionCount != null && questionCount > totalSubjectMaxQuestions) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "questionCount must be <= " + totalSubjectMaxQuestions + " for selected subjects in " + examCode
            );
        }
    }

    // Purpose: Handles the subjectNameById operation for this feature.
    // Inputs: Long subjectId
    // Output: String
    private String subjectNameById(Long subjectId) {
        if (subjectId == null) {
            return null;
        }
        return jdbcTemplate.query(
                "SELECT name FROM subjects WHERE id = ?",
                rs -> rs.next() ? rs.getString("name") : null,
                subjectId
        );
    }

    // Purpose: Handles the resolveChapterForTest operation for this feature.
    // Inputs: List<Question> questions, Set<Long> requestedChapterIds
    // Output: Chapter
    private Chapter resolveChapterForTest(List<Question> questions, Set<Long> requestedChapterIds) {
        Long chapterId = questions.stream()
                .map(Question::getChapterId)
                .filter(Objects::nonNull)
                .map(Integer::longValue)
                .findFirst()
                .orElseGet(() -> requestedChapterIds == null || requestedChapterIds.isEmpty()
                        ? null
                        : requestedChapterIds.iterator().next());

        Chapter chapter = new Chapter();
        chapter.setId(chapterId);
        if (requestedChapterIds != null && requestedChapterIds.size() > 1) {
            chapter.setName("Multiple Chapters");
            return chapter;
        }

        if (chapterId == null) {
            chapter.setName(null);
            return chapter;
        }
        String chapterName = jdbcTemplate.query(
                "SELECT name FROM chapters WHERE id = ?",
                rs -> rs.next() ? rs.getString("name") : null,
                chapterId
        );
        chapter.setName(chapterName);
        return chapter;
    }

    // Purpose: Handles the resolveExamId operation for this feature.
    // Inputs: Long examId, List<Question> questions
    // Output: Long
    private Long resolveExamId(Long examId, List<Question> questions) {
        if (examId != null) {
            return examId;
        }
        Long fromQuestion = questions.stream()
                .map(Question::getExamId)
                .filter(Objects::nonNull)
                .map(Integer::longValue)
                .findFirst()
                .orElse(null);
        if (fromQuestion != null) {
            return fromQuestion;
        }

        Long fallback = jdbcTemplate.query(
                "SELECT id FROM exams ORDER BY id LIMIT 1",
                rs -> rs.next() ? rs.getLong("id") : null
        );
        if (fallback != null) {
            return fallback;
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unable to resolve exam for test");
    }

    // Purpose: Handles the resolveExamIdByCodeStrict operation for this feature.
    // Inputs: String examCode
    // Output: Long
    private Long resolveExamIdByCodeStrict(String examCode) {
        Long examId = resolveExamIdByCodeLenient(examCode);
        if (examId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid examCode: " + examCode);
        }
        return examId;
    }

    // Purpose: Handles the resolveExamIdByCodeLenient operation for this feature.
    // Inputs: String examCode
    // Output: Long
    private Long resolveExamIdByCodeLenient(String examCode) {
        if (examCode == null || examCode.isBlank()) {
            return null;
        }
        String normalizedInput = normalizeExamToken(examCode);
        List<Long> ids = jdbcTemplate.query(
                "SELECT id FROM exams WHERE UPPER(REPLACE(name, ' ', '_')) = UPPER(?) LIMIT 1",
                (rs, rowNum) -> rs.getLong("id"),
                examCode.trim()
        );
        if (!ids.isEmpty()) {
            return ids.get(0);
        }
        List<ExamRow> rows = jdbcTemplate.query(
                "SELECT id, name FROM exams",
                (rs, rowNum) -> new ExamRow(rs.getLong("id"), rs.getString("name"))
        );
        return rows.stream()
                .filter(r -> normalizeExamToken(r.name()).equals(normalizedInput))
                .map(ExamRow::id)
                .findFirst()
                .orElse(null);
    }

    // Purpose: Handles the resolveSubjectIdByName operation for this feature.
    // Inputs: String subjectName
    // Output: Long
    private Long resolveSubjectIdByName(String subjectName) {
        String normalizedInput = normalizeSubject(subjectName);
        Long exactMatch = jdbcTemplate.query(
                "SELECT id FROM subjects WHERE UPPER(name) = UPPER(?) LIMIT 1",
                rs -> rs.next() ? rs.getLong("id") : null,
                normalizedInput
        );
        if (exactMatch != null) {
            return exactMatch;
        }
        List<SubjectRow> rows = jdbcTemplate.query(
                "SELECT id, name FROM subjects",
                (rs, rowNum) -> new SubjectRow(rs.getLong("id"), rs.getString("name"))
        );
        return rows.stream()
                .filter(r -> normalizeSubject(r.name()).equals(normalizedInput))
                .map(SubjectRow::id)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid subjectName: " + subjectName
                ));
    }

    // Purpose: Handles the normalizeExamToken operation for this feature.
    // Inputs: String value
    // Output: String
    private String normalizeExamToken(String value) {
        return value == null ? "" : value.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
    }

    private record FilterContext(Set<Long> subjectIds, Set<Long> topicIds, Set<Long> chapterIds) {
    }

    private record ExamRow(Long id, String name) {
    }

    private record SubjectRow(Long id, String name) {
    }

    private record TestPreset(int questionCount, int totalMarks, int durationMinutes) {
    }

    // Purpose: Handles the deleteTestWithDependencies operation for this feature.
    // Inputs: Test test
    // Output: void
    private void deleteTestWithDependencies(Test test) {
        if (test == null || test.getId() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found");
        }
        Long testId = test.getId();

        // Remove dependent attempt-answer rows first, then attempts, then the test.
        jdbcTemplate.update(
                "DELETE ta FROM test_answers ta JOIN test_attempts t ON ta.attempt_id = t.id WHERE t.test_id = ?",
                testId
        );
        jdbcTemplate.update("DELETE FROM test_attempts WHERE test_id = ?", testId);
        jdbcTemplate.update("DELETE FROM test_questions WHERE test_id = ?", testId);
        testRepository.deleteById(testId);
    }
}
