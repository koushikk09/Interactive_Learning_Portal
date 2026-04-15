package com.interactive_learning_portal.backend.testgeneration.service;

import com.interactive_learning_portal.backend.authnotes.entity.Teacher;
import com.interactive_learning_portal.backend.authnotes.repository.TeacherRepository;
import com.interactive_learning_portal.backend.coursemanagement.entity.Chapter;
import com.interactive_learning_portal.backend.coursemanagement.entity.Exam;
import com.interactive_learning_portal.backend.coursemanagement.entity.ExamSubjects;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.entity.Topic;
import com.interactive_learning_portal.backend.testgeneration.dto.InstructorSubjectQuestionView;
import com.interactive_learning_portal.backend.testgeneration.dto.InstructorSubjectTestCreateRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.InstructorSubjectTestView;
import com.interactive_learning_portal.backend.testgeneration.dto.LookupOption;
import com.interactive_learning_portal.backend.testgeneration.dto.QuestionOptionResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.SubjectTestAddQuestionsRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.SubjectTestRemoveQuestionsRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.SubjectTestScheduleRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.SubjectTestUpdateRequest;
import com.interactive_learning_portal.backend.testgeneration.entity.Question;
import com.interactive_learning_portal.backend.testgeneration.entity.QuestionOption;
import com.interactive_learning_portal.backend.testgeneration.entity.Test;
import com.interactive_learning_portal.backend.testgeneration.entity.TestQuestion;
import com.interactive_learning_portal.backend.testgeneration.enums.Status;
import com.interactive_learning_portal.backend.testgeneration.enums.TestType;
import com.interactive_learning_portal.backend.testgeneration.repository.QuestionRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.TestQuestionRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.TestRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.TestScheduleRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.ExamSubjectRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SubjectTestService {

    private final TestRepository testRepository;
    private final TestQuestionRepository testQuestionRepository;
    private final QuestionRepository questionRepository;
    private final ExamSubjectRepository examSubjectRepository;
    private final TeacherRepository teacherRepository;
    private final TestScheduleRepository testScheduleRepository;
    private final CatalogService catalogService;

    public SubjectTestService(TestRepository testRepository,
                              TestQuestionRepository testQuestionRepository,
                              QuestionRepository questionRepository,
                              ExamSubjectRepository examSubjectRepository,
                              TeacherRepository teacherRepository,
                              TestScheduleRepository testScheduleRepository,
                              CatalogService catalogService) {
        this.testRepository = testRepository;
        this.testQuestionRepository = testQuestionRepository;
        this.questionRepository = questionRepository;
        this.examSubjectRepository = examSubjectRepository;
        this.teacherRepository = teacherRepository;
        this.testScheduleRepository = testScheduleRepository;
        this.catalogService = catalogService;
    }

    public List<LookupOption> listAvailableExams(Long instructorId) {
        Set<Long> assignedSubjectIds = resolveAssignedSubjectIds(instructorId);
        if (assignedSubjectIds.isEmpty()) {
            return List.of();
        }

        return examSubjectRepository.findDistinctExamsBySubjectIds(assignedSubjectIds).stream()
                .sorted(Comparator.comparing(Exam::getName, String.CASE_INSENSITIVE_ORDER))
                .map(this::toLookupOption)
                .collect(Collectors.toList());
    }

    public List<LookupOption> listAvailableSubjects(Long instructorId, Long examId) {
        if (examId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "examId is required");
        }

        Set<Long> assignedSubjectIds = resolveAssignedSubjectIds(instructorId);
        if (assignedSubjectIds.isEmpty()) {
            return List.of();
        }

        return examSubjectRepository.findSubjectsByExamIdAndSubjectIds(examId, assignedSubjectIds).stream()
                .sorted(Comparator.comparing(Subject::getName, String.CASE_INSENSITIVE_ORDER))
                .map(this::toLookupOption)
                .collect(Collectors.toList());
    }

    public List<InstructorSubjectQuestionView> listAvailableQuestions(Long instructorId,
                                                                      Long examId,
                                                                      Long subjectId,
                                                                      Long topicId,
                                                                      Long chapterId,
                                                                      String questionType,
                                                                      String search) {
        validateExamSubjectAccess(instructorId, examId, subjectId);

        return questionRepository.findByExamIdAndExamSubjectMapping_Subject_Id(Math.toIntExact(examId), subjectId).stream()
                .filter(question -> matchesTopic(question, topicId))
                .filter(question -> matchesChapter(question, chapterId))
                .filter(question -> matchesQuestionType(question.getQuestionType(), questionType))
                .filter(question -> matchesSearch(question.getQuestionText(), search))
                .sorted(Comparator.comparing(Question::getId).reversed())
                .map(this::mapQuestion)
                .collect(Collectors.toList());
    }

    private boolean matchesTopic(Question question, Long topicId) {
        if (topicId == null) {
            return true;
        }
        Integer questionTopicId = question.getTopicId();
        return questionTopicId != null && topicId.equals(questionTopicId.longValue());
    }

    private boolean matchesChapter(Question question, Long chapterId) {
        if (chapterId == null) {
            return true;
        }
        Integer questionChapterId = question.getChapterId();
        return questionChapterId != null && chapterId.equals(questionChapterId.longValue());
    }

    public List<LookupOption> listAvailableTopics(Long instructorId, Long subjectId) {
        List<Topic> topics = catalogService.getTopicsBySubject(subjectId);
        return topics.stream()
                .map(topic -> new LookupOption(topic.getId(), topic.getName()))
                .collect(Collectors.toList());
    }

    public List<LookupOption> listAvailableChapters(Long instructorId, Long subjectId, Long topicId) {
        if (subjectId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "subjectId is required");
        }
        Set<Long> assignedSubjectIds = resolveAssignedSubjectIds(instructorId);
        if (!assignedSubjectIds.contains(subjectId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "subjectId is not assigned to this instructor");
        }

        List<Chapter> chapters = catalogService.getChaptersByTopic(subjectId, topicId);
        return chapters.stream()
                .map(chapter -> new LookupOption(chapter.getId(), chapter.getName()))
                .collect(Collectors.toList());
    }

    public InstructorSubjectTestView createTest(InstructorSubjectTestCreateRequest request, Long instructorId) {
        ExamSubjects mapping = validateExamSubjectAccess(instructorId, request.getExamId(), request.getSubjectId());
        List<Question> selectedQuestions = resolveQuestionsForSubject(
                request.getQuestionIds(),
                request.getExamId(),
                request.getSubjectId()
        );

        int durationMinutes = resolveDurationMinutes(
                request.getDurationMinutes(),
                request.getStartTime(),
                request.getEndTime()
        );

        Test test = new Test();
        test.setCourseId((long)1);
        test.setExamId(request.getExamId());
        test.setExamSubjectMapping(mapping);
        test.setCreatedBy(instructorId);
        test.setCreatedRole("TEACHER");
        test.setCreatedAt(LocalDateTime.now());
        test.setTitle(request.getTestName().trim());
        test.setDurationMinutes(durationMinutes);
        test.setTestType(TestType.EXAM);
        test.setStatus(Status.DRAFT);
        test.setTotalQuestions(0);
        test.setTotalMarks(0);

        testRepository.save(test);
        replaceQuestionsInternal(test, selectedQuestions);
        applySchedule(test, request.getStartTime(), request.getEndTime());

        return mapToView(refreshOwnedTest(test.getId(), instructorId));
    }

    @Transactional
    public InstructorSubjectTestView addQuestions(Long testId,
                                                  SubjectTestAddQuestionsRequest request,
                                                  Long instructorId) {
        Test test = getOwnedTest(testId, instructorId);
        List<Question> selectedQuestions = resolveQuestionsForSubject(
                request.questionIds,
                test.getExamId(),
                test.getSubjectId()
        );

        addQuestionsInternal(test, selectedQuestions);
        return mapToView(refreshOwnedTest(testId, instructorId));
    }

    @Transactional
    public InstructorSubjectTestView replaceQuestions(Long testId,
                                                      SubjectTestAddQuestionsRequest request,
                                                      Long instructorId) {
        Test test = getOwnedTest(testId, instructorId);
        List<Question> selectedQuestions = resolveQuestionsForSubject(
                request.questionIds,
                test.getExamId(),
                test.getSubjectId()
        );

        replaceQuestionsInternal(test, selectedQuestions);
        return mapToView(refreshOwnedTest(testId, instructorId));
    }

    @Transactional
    public InstructorSubjectTestView removeQuestions(Long testId,
                                                     SubjectTestRemoveQuestionsRequest request,
                                                     Long instructorId) {
        Test test = getOwnedTest(testId, instructorId);
        List<TestQuestion> existing = testQuestionRepository.findByTestId(testId);
        List<TestQuestion> toRemove = existing.stream()
                .filter(testQuestion -> request.questionIds.contains(testQuestion.getQuestion().getId()))
                .collect(Collectors.toList());

        if (!toRemove.isEmpty()) {
            testQuestionRepository.deleteAll(toRemove);
            refreshTestSummary(test);
        }

        return mapToView(refreshOwnedTest(testId, instructorId));
    }

    public InstructorSubjectTestView updateTest(Long testId,
                                                SubjectTestUpdateRequest request,
                                                Long instructorId) {
        Test test = getOwnedTest(testId, instructorId);

        if (request.getTestName() != null && !request.getTestName().isBlank()) {
            test.setTitle(request.getTestName().trim());
        }

        Long nextExamId = request.getExamId() != null ? request.getExamId() : test.getExamId();
        Long nextSubjectId = request.getSubjectId() != null ? request.getSubjectId() : test.getSubjectId();
        if (!Objects.equals(nextExamId, test.getExamId()) || !Objects.equals(nextSubjectId, test.getSubjectId())) {
            ExamSubjects mapping = validateExamSubjectAccess(instructorId, nextExamId, nextSubjectId);
            test.setExamId(nextExamId);
            test.setExamSubjectMapping(mapping);
        }

        if (request.getDurationMinutes() != null) {
            validatePositiveDuration(request.getDurationMinutes());
            TestScheduleRepository.TestScheduleWindow existingSchedule = testScheduleRepository.findByTestId(testId).orElse(null);
            if (existingSchedule != null) {
                validateScheduleWindow(existingSchedule.startTime(), existingSchedule.endTime(), request.getDurationMinutes());
            }
            test.setDurationMinutes(request.getDurationMinutes());
        }

        if (request.getStartTime() != null || request.getEndTime() != null) {
            if (request.getStartTime() == null || request.getEndTime() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Both startTime and endTime are required when updating the schedule"
                );
            }
            int durationMinutes = request.getDurationMinutes() != null
                    ? request.getDurationMinutes()
                    : (test.getDurationMinutes() == null
                        ? resolveDurationMinutes(null, request.getStartTime(), request.getEndTime())
                        : test.getDurationMinutes());
            test.setDurationMinutes(durationMinutes);
            validateScheduleWindow(request.getStartTime(), request.getEndTime(), durationMinutes);
            testRepository.save(test);
            applySchedule(test, request.getStartTime(), request.getEndTime());
        } else {
            testRepository.save(test);
        }

        return mapToView(refreshOwnedTest(testId, instructorId));
    }

    public InstructorSubjectTestView getTest(Long testId, Long instructorId) {
        return mapToView(getOwnedTest(testId, instructorId));
    }

    public List<InstructorSubjectTestView> listTests(Long instructorId, Long subjectId) {
        return testRepository.findByCreatedByWithQuestions(instructorId).stream()
                .filter(this::isInstructorExamTest)
                .filter(test -> test.getStatus() != Status.INACTIVE)
                .filter(test -> subjectId == null || Objects.equals(test.getSubjectId(), subjectId))
                .sorted(Comparator.comparing(Test::getId).reversed())
                .map(this::mapToView)
                .collect(Collectors.toList());
    }

    public InstructorSubjectTestView publishTest(Long testId,
                                                 SubjectTestScheduleRequest request,
                                                 Long instructorId) {
        Test test = getOwnedTest(testId, instructorId);
        int durationMinutes = test.getDurationMinutes() == null
                ? resolveDurationMinutes(null, request.startTime, request.endTime)
                : test.getDurationMinutes();

        test.setDurationMinutes(durationMinutes);
        testRepository.save(test);
        applySchedule(test, request.startTime, request.endTime);
        return mapToView(refreshOwnedTest(testId, instructorId));
    }

    @Transactional
    public void deleteTest(Long testId, Long instructorId) {
        Test test = getOwnedTest(testId, instructorId);
        testScheduleRepository.clearSchedule(testId);
        testQuestionRepository.deleteByTestId(testId);
        testRepository.delete(test);
    }

    private boolean isInstructorExamTest(Test test) {
        return test != null && test.getTestType() == TestType.EXAM;
    }

    private void addQuestionsInternal(Test test, List<Question> questions) {
        List<TestQuestion> existing = testQuestionRepository.findByTestId(test.getId());
        Set<Long> existingQuestionIds = existing.stream()
                .map(testQuestion -> testQuestion.getQuestion().getId())
                .collect(Collectors.toSet());

        int nextDisplayOrder = existing.stream()
                .map(TestQuestion::getDisplayOrder)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(0) + 1;

        List<TestQuestion> mappings = new ArrayList<>();
        for (Question question : questions) {
            if (existingQuestionIds.contains(question.getId())) {
                continue;
            }

            TestQuestion mapping = new TestQuestion();
            mapping.setTest(test);
            mapping.setQuestion(question);
            mapping.setMarks(question.getMarks());
            mapping.setDisplayOrder(nextDisplayOrder++);
            mappings.add(mapping);
        }

        if (!mappings.isEmpty()) {
            testQuestionRepository.saveAll(mappings);
            refreshTestSummary(test);
        }
    }

    private void replaceQuestionsInternal(Test test, List<Question> questions) {
        testQuestionRepository.deleteByTestIdImmediate(test.getId());

        List<TestQuestion> mappings = new ArrayList<>();
        int displayOrder = 1;
        Set<Long> seenQuestionIds = new java.util.HashSet<>();
        for (Question question : questions) {
            if (seenQuestionIds.contains(question.getId())) {
                continue;
            }
            seenQuestionIds.add(question.getId());

            TestQuestion mapping = new TestQuestion();
            mapping.setTest(test);
            mapping.setQuestion(question);
            mapping.setMarks(question.getMarks());
            mapping.setDisplayOrder(displayOrder++);
            mappings.add(mapping);
        }

        if (!mappings.isEmpty()) {
            testQuestionRepository.saveAll(mappings);
        }
        refreshTestSummary(test);
    }

    private void refreshTestSummary(Test test) {
        List<TestQuestion> mappings = testQuestionRepository.findByTestId(test.getId()).stream()
                .sorted(Comparator.comparing(
                        mapping -> mapping.getDisplayOrder() == null ? Integer.MAX_VALUE : mapping.getDisplayOrder()))
                .collect(Collectors.toList());

        int totalMarks = mappings.stream()
                .map(TestQuestion::getMarks)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();

        test.setTotalQuestions(mappings.size());
        test.setTotalMarks(totalMarks);
        test.setTestQuestions(mappings);
        testRepository.save(test);
    }

    private void applySchedule(Test test, LocalDateTime startTime, LocalDateTime endTime) {
        int durationMinutes = test.getDurationMinutes() == null
                ? resolveDurationMinutes(null, startTime, endTime)
                : test.getDurationMinutes();

        validateScheduleWindow(startTime, endTime, durationMinutes);
        test.setDurationMinutes(durationMinutes);
        test.setStatus(Status.PUBLISHED);
        testRepository.save(test);
        testScheduleRepository.saveSchedule(test.getId(), startTime, endTime);
    }

    private List<Question> resolveQuestionsForSubject(List<Long> questionIds,
                                                     Long examId,
                                                     Long subjectId) {
        if (questionIds == null || questionIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one questionId is required");
        }

        List<Long> orderedIds = questionIds.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.collectingAndThen(
                        Collectors.toCollection(LinkedHashSet::new),
                        ArrayList::new
                ));

        if (orderedIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one valid questionId is required");
        }

        List<Question> questions = questionRepository.findByIdIn(orderedIds);
        if (questions.size() != orderedIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Some questions were not found");
        }

        Map<Long, Question> byId = questions.stream()
                .collect(Collectors.toMap(Question::getId, question -> question));

        List<Question> orderedQuestions = orderedIds.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        for (Question question : orderedQuestions) {
            if (!matchesExam(question, examId) || !matchesSubject(question, subjectId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "All questions must belong to the selected exam and subject"
                );
            }
            if (!isSupportedQuestionType(question.getQuestionType())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Only MCQ, MSQ, and numerical questions can be scheduled"
                );
            }
        }

        return orderedQuestions;
    }

    private boolean matchesExam(Question question, Long examId) {
        return question != null
                && question.getExamId() != null
                && examId != null
                && examId.equals(question.getExamId().longValue());
    }

    private boolean matchesSubject(Question question, Long subjectId) {
        return question != null
                && question.getSubjectId() != null
                && subjectId != null
                && subjectId.equals(question.getSubjectId().longValue());
    }

    private Test getOwnedTest(Long testId, Long instructorId) {
        return testRepository.findByIdAndCreatedByWithQuestions(testId, instructorId)
                .filter(this::isInstructorExamTest)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found"));
    }

    private Test refreshOwnedTest(Long testId, Long instructorId) {
        return getOwnedTest(testId, instructorId);
    }

    private InstructorSubjectTestView mapToView(Test test) {
        InstructorSubjectTestView view = new InstructorSubjectTestView();
        TestScheduleRepository.TestScheduleWindow schedule = testScheduleRepository.findByTestId(test.getId()).orElse(null);

        view.setTestId(test.getId());
        view.setCreatorId(test.getCreatedBy());
        view.setTestName(test.getTitle());
        view.setExamId(test.getExamId());
        view.setExamName(test.getExamSubjectMapping() != null && test.getExamSubjectMapping().getExam() != null
                ? test.getExamSubjectMapping().getExam().getName()
                : null);
        view.setSubjectId(test.getSubjectId());
        view.setSubjectName(test.getExamSubjectMapping() != null && test.getExamSubjectMapping().getSubject() != null
                ? test.getExamSubjectMapping().getSubject().getName()
                : null);
        view.setStatus(test.getStatus() == null ? Status.DRAFT.name() : test.getStatus().name());
        view.setTotalQuestions(test.getTotalQuestions());
        view.setTotalMarks(test.getTotalMarks());
        view.setDurationMinutes(test.getDurationMinutes());
        view.setStartTime(schedule == null ? null : schedule.startTime());
        view.setEndTime(schedule == null ? null : schedule.endTime());
        view.setQuestions((test.getTestQuestions() == null ? List.<TestQuestion>of() : test.getTestQuestions()).stream()
                .sorted(Comparator.comparing(
                        mapping -> mapping.getDisplayOrder() == null ? Integer.MAX_VALUE : mapping.getDisplayOrder()))
                .map(TestQuestion::getQuestion)
                .filter(Objects::nonNull)
                .map(this::mapQuestion)
                .collect(Collectors.toList()));
        return view;
    }

    private InstructorSubjectQuestionView mapQuestion(Question question) {
        InstructorSubjectQuestionView view = new InstructorSubjectQuestionView();
        view.setQuestionId(question.getId());
        view.setExamId(question.getExamId());
        view.setExamName(question.getExamSubjectMapping() != null && question.getExamSubjectMapping().getExam() != null
                ? question.getExamSubjectMapping().getExam().getName()
                : question.getExamName());
        view.setSubjectId(question.getSubjectId());
        view.setSubjectName(question.getExamSubjectMapping() != null && question.getExamSubjectMapping().getSubject() != null
                ? question.getExamSubjectMapping().getSubject().getName()
                : question.getSubjectName());
        view.setTopicId(question.getTopicId());
        view.setTopicName(question.getTopicName());
        view.setChapterId(question.getChapterId());
        view.setChapterName(question.getChapterName());
        view.setQuestionText(question.getQuestionText());
        view.setQuestionType(normalizeQuestionType(question.getQuestionType()));
        view.setDifficulty(question.getDifficulty());
        view.setMarks(question.getMarks());
        view.setNumericalMin(question.getNumericalMin());
        view.setNumericalMax(question.getNumericalMax());
        view.setOptions((question.getOptions() == null ? List.<QuestionOption>of() : question.getOptions()).stream()
                .map(this::mapOption)
                .collect(Collectors.toList()));
        return view;
    }

    private QuestionOptionResponse mapOption(QuestionOption option) {
        QuestionOptionResponse response = new QuestionOptionResponse();
        response.setId(option.getId());
        response.setOptionText(option.getOptionText());
        response.setOptionImageUrl(option.getOptionImageUrl());
        response.setCorrect(option.isCorrect());
        return response;
    }

    private LookupOption toLookupOption(Exam exam) {
        LookupOption option = new LookupOption();
        option.setId(exam.getId());
        option.setName(exam.getName());
        return option;
    }

    private LookupOption toLookupOption(Subject subject) {
        LookupOption option = new LookupOption();
        option.setId(subject.getId());
        option.setName(subject.getName());
        return option;
    }

    private ExamSubjects validateExamSubjectAccess(Long instructorId, Long examId, Long subjectId) {
        if (examId == null || subjectId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "examId and subjectId are required");
        }

        Set<Long> assignedSubjectIds = resolveAssignedSubjectIds(instructorId);
        if (!assignedSubjectIds.contains(subjectId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "subjectId is not assigned to this instructor");
        }

        return examSubjectRepository.findByExamIdAndSubjectId(examId, subjectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Selected exam does not include the selected subject"
                ));
    }

    private Set<Long> resolveAssignedSubjectIds(Long instructorId) {
        Teacher teacher = teacherRepository.findByUserIdWithSubjects(instructorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Instructor profile not found"));
        if (teacher.getSubjects() == null || teacher.getSubjects().isEmpty()) {
            return Set.of();
        }

        return teacher.getSubjects().stream()
                .map(Subject::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    private int resolveDurationMinutes(Integer durationMinutes,
                                       LocalDateTime startTime,
                                       LocalDateTime endTime) {
        if (durationMinutes != null) {
            validatePositiveDuration(durationMinutes);
            validateScheduleWindow(startTime, endTime, durationMinutes);
            return durationMinutes;
        }

        long minutes = ChronoUnit.MINUTES.between(startTime, endTime);
        if (minutes <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "endTime must be after startTime");
        }
        if (minutes > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "durationMinutes is too large");
        }
        return (int) minutes;
    }

    private void validatePositiveDuration(Integer durationMinutes) {
        if (durationMinutes == null || durationMinutes <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "durationMinutes must be greater than 0");
        }
    }

    private void validateScheduleWindow(LocalDateTime startTime,
                                        LocalDateTime endTime,
                                        Integer durationMinutes) {
        if (startTime == null || endTime == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "startTime and endTime are required");
        }
        if (!endTime.isAfter(startTime)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "endTime must be after startTime");
        }

        if (durationMinutes != null) {
            long windowMinutes = ChronoUnit.MINUTES.between(startTime, endTime);
            if (windowMinutes < durationMinutes) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "durationMinutes must fit within the selected schedule window"
                );
            }
        }
    }

    private boolean matchesSearch(String questionText, String search) {
        if (search == null || search.isBlank()) {
            return true;
        }
        String haystack = questionText == null ? "" : questionText.toLowerCase(Locale.ROOT);
        return haystack.contains(search.trim().toLowerCase(Locale.ROOT));
    }

    private boolean matchesQuestionType(String actualType, String requestedType) {
        if (requestedType == null || requestedType.isBlank()) {
            return isSupportedQuestionType(actualType);
        }
        return normalizeQuestionType(actualType).equals(normalizeQuestionType(requestedType));
    }

    private boolean isSupportedQuestionType(String questionType) {
        String normalized = normalizeQuestionType(questionType);
        return "MCQ".equals(normalized) || "MSQ".equals(normalized) || "NUMERICAL".equals(normalized);
    }

    private String normalizeQuestionType(String questionType) {
        if (questionType == null) {
            return "UNKNOWN";
        }

        String normalized = questionType.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "MCQ" -> "MCQ";
            case "MSQ", "MULTI_SELECT", "MULTI_CORRECT" -> "MSQ";
            case "NUMERICAL", "NAT" -> "NUMERICAL";
            default -> normalized;
        };
    }
}
