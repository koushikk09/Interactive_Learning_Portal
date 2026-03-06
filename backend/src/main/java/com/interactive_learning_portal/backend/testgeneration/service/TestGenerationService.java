package com.interactive_learning_portal.backend.testgeneration.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.interactive_learning_portal.backend.coursemanagement.entity.Chapter;
import com.interactive_learning_portal.backend.testgeneration.dto.TestViewResponse;
import com.interactive_learning_portal.backend.testgeneration.entity.Question;
import com.interactive_learning_portal.backend.testgeneration.entity.Test;
import com.interactive_learning_portal.backend.testgeneration.entity.TestQuestion;
import com.interactive_learning_portal.backend.testgeneration.enums.Difficulty;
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

    public TestGenerationService(QuestionRepository questionRepository,
            TestRepository testRepository,
            CatalogService catalogService,
            JdbcTemplate jdbcTemplate) {
        this.questionRepository = questionRepository;
        this.testRepository = testRepository;
        this.catalogService = catalogService;
        this.jdbcTemplate = jdbcTemplate;
    }

    public Test createPracticeTest(String testName,
            String examCode,
            Long subjectId,
            Long topicId,
            Long chapterId,
            String subjectName,
            String topicName,
            String chapterName,
            Integer questionCount,
            String createdRole) {

        if (questionCount == null || questionCount <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionCount is required");
        }

        CatalogService.CatalogContext catalog = catalogService.resolveCatalogContext(
                subjectId, topicId, chapterId, subjectName, topicName, chapterName
        );
        validateExamConstraints(examCode, catalog.subjectName(), questionCount, null);

        List<Question> questions =
                questionRepository.findBySubjectIdAndTopicIdAndChapterId(
                        catalog.subjectId(),
                        catalog.topicId(),
                        Math.toIntExact(catalog.chapterId()));

        if (questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No questions found");
        }

        if (questionCount > questions.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Requested questionCount exceeds available questions");
        }

        questions = questions.subList(0, questionCount);

        Chapter chapter = new Chapter();
        chapter.setId(catalog.chapterId());
        chapter.setTitle(catalog.chapterName());

        return buildAndSaveTest(testName, TestType.PRACTICE, chapter, questions, null, createdRole);
    }

    public Test createCustomTest(String testName,
            String examCode,
            Long subjectId,
            Long topicId,
            Long chapterId,
            String subjectName,
            String topicName,
            String chapterName,
            Difficulty difficulty,
            Integer questionCount,
            Integer durationMinutes,
            String createdRole) {
        if (difficulty == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "difficulty is required");
        }
        if (questionCount == null || questionCount <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionCount is required");
        }
        if (durationMinutes == null || durationMinutes <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "durationMinutes is required");
        }

        CatalogService.CatalogContext catalog = catalogService.resolveCatalogContext(
                subjectId, topicId, chapterId, subjectName, topicName, chapterName
        );
        validateExamConstraints(examCode, catalog.subjectName(), questionCount, durationMinutes);

        List<Question> questions =
                questionRepository.findBySubjectIdAndTopicIdAndChapterIdAndDifficulty(
                        catalog.subjectId(),
                        catalog.topicId(),
                        Math.toIntExact(catalog.chapterId()),
                        difficulty.name());

        if (questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No questions found");
        }

        Collections.shuffle(questions);
        questions = questions.subList(0, Math.min(questionCount, questions.size()));

        Chapter chapter = new Chapter();
        chapter.setId(catalog.chapterId());
        chapter.setTitle(catalog.chapterName());

        return buildAndSaveTest(testName, TestType.CUSTOM, chapter, questions, durationMinutes, createdRole);
    }

    public List<Test> getAllTests() {
        return testRepository.findAll();
    }

    public List<TestViewResponse> toTestResponses(List<Test> tests, boolean includeHints) {
        List<Test> ordered = tests.stream()
                .sorted((a, b) -> Long.compare(
                        a.getId() == null ? Long.MAX_VALUE : a.getId(),
                        b.getId() == null ? Long.MAX_VALUE : b.getId()))
                .collect(Collectors.toList());
        return java.util.stream.IntStream.range(0, ordered.size())
                .mapToObj(i -> toTestResponse(ordered.get(i), includeHints, i + 1))
                .collect(Collectors.toList());
    }

    public TestViewResponse toTestResponse(Test test, boolean includeHints) {
        Integer testNumber = resolveTestNumber(test);
        return toTestResponse(test, includeHints, testNumber);
    }

    private TestViewResponse toTestResponse(Test test, boolean includeHints, Integer testNumber) {
        TestViewResponse response = new TestViewResponse();
        response.setTestNumber(testNumber);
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

    public Test getTestById(Long testId) {
        return testRepository.findById(testId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found"));
    }

    public Test getTestByName(String testName) {
        return testRepository.findByTitleIgnoreCase(testName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found"));
    }

    public Test getTestByNumber(Integer testNumber) {
        return resolveTestByNumber(testNumber);
    }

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

    public Test updateTestByNumber(Integer testNumber, String updatedTestName, Integer durationMinutes, Status status) {
        Test test = resolveTestByNumber(testNumber);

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
    public void deleteTestByName(String testName) {
        Test test = getTestByName(testName);
        deleteTestWithDependencies(test);
    }

    @Transactional
    public void deleteTestByNumber(Integer testNumber) {
        deleteTestWithDependencies(resolveTestByNumber(testNumber));
    }

    public Test addQuestionsToTestByName(String testName, List<String> questionTexts) {
        if (questionTexts == null || questionTexts.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionTexts cannot be empty");
        }

        Test test = getTestByName(testName);
        List<String> normalized = questionTexts.stream()
                .map(text -> text == null ? "" : text.trim().toLowerCase(Locale.ROOT))
                .filter(text -> !text.isBlank())
                .collect(Collectors.toList());
        if (normalized.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionTexts cannot be empty");
        }

        List<Question> questions = questionRepository.findByQuestionTextsIgnoreCase(normalized);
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

    public Test addQuestionsToTestByNumber(Integer testNumber, List<String> questionTexts) {
        if (questionTexts == null || questionTexts.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionTexts cannot be empty");
        }

        Test test = resolveTestByNumber(testNumber);
        List<String> normalized = questionTexts.stream()
                .map(text -> text == null ? "" : text.trim().toLowerCase(Locale.ROOT))
                .filter(text -> !text.isBlank())
                .collect(Collectors.toList());
        if (normalized.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionTexts cannot be empty");
        }

        List<Question> questions = questionRepository.findByQuestionTextsIgnoreCase(normalized);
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

    private Test buildAndSaveTest(String testName,
            TestType testType,
            Chapter chapter,
            List<Question> questions,
            Integer durationMinutes,
            String createdRole) {

        Test test = new Test();
        test.setTestName(testName);
        test.setTestType(testType);
        test.setStatus(Status.PUBLISHED);
        test.setCreatedAt(LocalDateTime.now());
        test.setDurationMinutes(durationMinutes);
        test.setChapterId(chapter.getId());
        test.setChapterName(chapter.getTitle());
        test.setCourseId(questions.isEmpty() || questions.get(0).getCourseId() == null
                ? 1L
                : questions.get(0).getCourseId().longValue());
        test.setCreatedBy(1L);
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

        int totalMarks = questions.stream()
                .mapToInt(q -> q.getMarks() != null ? q.getMarks() : 1)
                .sum();

        test.setTotalMarks(totalMarks);
        test.setTestQuestions(testQuestions);

        return testRepository.save(test);
    }

    private TestViewResponse.QuestionView toQuestionView(TestQuestion testQuestion, boolean includeHints) {
        TestViewResponse.QuestionView view = new TestViewResponse.QuestionView();
        Question question = testQuestion.getQuestion();
        if (question == null) {
            return view;
        }
        view.setQuestionText(question.getQuestionText());
        view.setContentFormat(ContentFormatUtil.infer(question.getQuestionText()).name());
        view.setDifficulty(question.getDifficulty());
        view.setQuestionType(question.getQuestionType());
        view.setMarks(question.getMarks());
        view.setHint(includeHints ? question.getHint() : null);
        view.setOptions(
                question.getOptions() == null ? List.of()
                        : question.getOptions().stream().map(qo -> qo.getOptionText()).collect(Collectors.toList())
        );
        return view;
    }

    private Test resolveTestByNumber(Integer testNumber) {
        if (testNumber == null || testNumber <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "testNumber must be at least 1");
        }
        List<Test> ordered = getAllTests().stream()
                .sorted((a, b) -> Long.compare(
                        a.getId() == null ? Long.MAX_VALUE : a.getId(),
                        b.getId() == null ? Long.MAX_VALUE : b.getId()))
                .collect(Collectors.toList());
        if (testNumber > ordered.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "testNumber " + testNumber + " is out of range. Total tests: " + ordered.size()
            );
        }
        return ordered.get(testNumber - 1);
    }

    private Integer resolveTestNumber(Test test) {
        if (test == null || test.getId() == null) {
            return null;
        }
        List<Test> ordered = getAllTests().stream()
                .sorted((a, b) -> Long.compare(
                        a.getId() == null ? Long.MAX_VALUE : a.getId(),
                        b.getId() == null ? Long.MAX_VALUE : b.getId()))
                .collect(Collectors.toList());
        for (int i = 0; i < ordered.size(); i++) {
            Long id = ordered.get(i).getId();
            if (id != null && id.equals(test.getId())) {
                return i + 1;
            }
        }
        return null;
    }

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

        Integer examDuration = jdbcTemplate.query(
                "SELECT total_duration_minutes FROM exam_templates WHERE UPPER(code) = UPPER(?) AND is_active = true",
                rs -> rs.next() ? rs.getInt("total_duration_minutes") : null,
                examCode.trim()
        );
        if (examDuration == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid examCode: " + examCode);
        }

        Integer minutesPerQuestion = jdbcTemplate.query(
                "SELECT minutes_per_question FROM exam_subject_templates " +
                        "WHERE UPPER(exam_code) = UPPER(?) AND UPPER(subject_name) = UPPER(?)",
                rs -> rs.next() ? rs.getInt("minutes_per_question") : null,
                examCode.trim(),
                normalizeSubject(subjectName)
        );
        Integer maxQuestions = jdbcTemplate.query(
                "SELECT max_questions FROM exam_subject_templates " +
                        "WHERE UPPER(exam_code) = UPPER(?) AND UPPER(subject_name) = UPPER(?)",
                rs -> rs.next() ? rs.getInt("max_questions") : null,
                examCode.trim(),
                normalizeSubject(subjectName)
        );

        if (maxQuestions == null || maxQuestions <= 0 || minutesPerQuestion == null || minutesPerQuestion <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No exam rule found for subject '" + subjectName + "' in exam '" + examCode + "'"
            );
        }

        if (questionCount != null && questionCount > maxQuestions) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "questionCount must be <= " + maxQuestions + " for " + subjectName + " in " + examCode
            );
        }

        if (durationMinutes != null) {
            int subjectMaxDuration = Objects.requireNonNullElse(questionCount, 0) * minutesPerQuestion;
            if (durationMinutes > subjectMaxDuration) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "durationMinutes must be <= " + subjectMaxDuration
                                + " based on selected questionCount for " + subjectName
                );
            }
            if (durationMinutes > examDuration) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "durationMinutes must be <= exam duration " + examDuration + " for " + examCode
                );
            }
        }
    }

    private String normalizeSubject(String subjectName) {
        String normalized = subjectName.trim().toUpperCase(Locale.ROOT);
        if (normalized.equals("MATHS")) {
            return "MATHEMATICS";
        }
        return normalized;
    }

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
