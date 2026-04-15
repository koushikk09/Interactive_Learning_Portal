/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Contains business logic for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.interactive_learning_portal.backend.authnotes.entity.Student;
import com.interactive_learning_portal.backend.authnotes.repository.StudentRepository;
import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
import com.interactive_learning_portal.backend.testgeneration.dto.ExamWritingAttemptResponse;
import com.interactive_learning_portal.backend.testgeneration.dto.StudentAttemptSummaryResponse;
import com.interactive_learning_portal.backend.testgeneration.entity.QuestionOption;
import com.interactive_learning_portal.backend.testgeneration.entity.Test;
import com.interactive_learning_portal.backend.testgeneration.entity.TestAttempt;
import com.interactive_learning_portal.backend.testgeneration.entity.TestAttemptQuestion;
import com.interactive_learning_portal.backend.testgeneration.entity.TestQuestion;
import com.interactive_learning_portal.backend.testgeneration.enums.Status;
import com.interactive_learning_portal.backend.testgeneration.enums.TestType;
import com.interactive_learning_portal.backend.testgeneration.dto.SubmitTestRequest;
import com.interactive_learning_portal.backend.testgeneration.repository.TestAttemptQuestionRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.TestAttemptRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.TestRepository;
import com.interactive_learning_portal.backend.testgeneration.repository.TestScheduleRepository;

@Service
public class TestAttemptService {
    private static final Long NUMERICAL_RESPONSE_SENTINEL = -1L;

    private final TestAttemptRepository testAttemptRepository;
    private final TestAttemptQuestionRepository attemptQuestionRepository;
    private final TestRepository testRepository;
    private final StudentRepository studentRepository;
    private final TestScheduleRepository testScheduleRepository;

    public TestAttemptService(
            TestAttemptRepository testAttemptRepository,
            TestAttemptQuestionRepository attemptQuestionRepository,
            TestRepository testRepository,
            StudentRepository studentRepository,
            TestScheduleRepository testScheduleRepository) {

        this.testAttemptRepository = testAttemptRepository;
        this.attemptQuestionRepository = attemptQuestionRepository;
        this.testRepository = testRepository;
        this.studentRepository = studentRepository;
        this.testScheduleRepository = testScheduleRepository;
    }

    // Purpose: Handles the getAttemptById operation for this feature.
    // Inputs: Long attemptId
    // Output: TestAttempt
    public TestAttempt getAttemptById(Long attemptId) {
        TestAttempt attempt = testAttemptRepository.findByIdWithQuestions(attemptId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attempt not found"));
        populateAttemptDuration(attempt);
        return attempt;
    }

    @Transactional
    // Purpose: Handles the startTestAttempt operation for this feature.
    // Inputs: Long testId, CustomUserDetails userDetails
    // Output: TestAttempt
    public TestAttempt startTestAttempt(Long testId, CustomUserDetails userDetails) {
        Test test = testRepository.findByIdWithQuestions(testId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found"));

        if (test.getTestQuestions() == null || test.getTestQuestions().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Test has no questions");
        }
        validateScheduledWindowForStart(test);

        Long studentId = resolveActiveStudentId(userDetails);

        TestAttempt attempt = new TestAttempt();
        attempt.setTestId(testId);
        attempt.setStudentId(studentId);
        attempt.setAttemptNumber((int) testAttemptRepository.countByTestIdAndStudentId(testId, studentId) + 1);
        attempt.setStatus(Status.IN_PROGRESS);
        attempt.setStartedAt(LocalDateTime.now());
        attempt.setTotalQuestions(test.getTestQuestions().size());

        TestAttempt savedAttempt = testAttemptRepository.save(attempt);
        savedAttempt.setDurationMinutes(test.getDurationMinutes());

        List<TestAttemptQuestion> attemptQuestions = new ArrayList<>(test.getTestQuestions().size());
        for (TestQuestion tq : test.getTestQuestions()) {
            TestAttemptQuestion aq = new TestAttemptQuestion();
            aq.setTestAttempt(savedAttempt);
            aq.setQuestion(tq.getQuestion());
            aq.setCorrect(false);
            aq.setMaxMarks(tq.getMarks() != null ? tq.getMarks() : 1);
            if (test.getTestType() == TestType.PRACTICE && tq.getQuestion() != null) {
                aq.setHint(tq.getQuestion().getHint());
            } else {
                aq.setHint(null);
            }
            attemptQuestions.add(aq);
        }

        List<TestAttemptQuestion> savedQuestions = attemptQuestionRepository.saveAll(attemptQuestions);
        savedAttempt.setTestAttemptQuestions(savedQuestions);

        return savedAttempt;
    }

    // Purpose: Handles the submitAnswer operation for this feature.
    // Inputs: Long attemptId, Long attemptQuestionId, List<Long> selectedOptionIds
    // Output: TestAttemptQuestion
    public TestAttemptQuestion submitAnswer(
            Long attemptId,
            Long attemptQuestionId,
            List<Long> selectedOptionIds,
            String numericalAnswer) {

        return applySubmittedAnswer(attemptId, attemptQuestionId, selectedOptionIds, numericalAnswer, true);
    }

    // Purpose: Handles the applySubmittedAnswer operation for this feature.
    // Inputs: Long attemptId, Long attemptQuestionId, List<Long> selectedOptionIds, boolean updateRunningScore
    // Output: TestAttemptQuestion
    private TestAttemptQuestion applySubmittedAnswer(
            Long attemptId,
            Long attemptQuestionId,
            List<Long> selectedOptionIds,
            String numericalAnswer,
            boolean updateRunningScore) {

        TestAttemptQuestion attemptQuestion = attemptQuestionRepository.findById(attemptQuestionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attempt question not found"));

        if (attemptQuestion.getTestAttempt() == null || !attemptId.equals(attemptQuestion.getTestAttempt().getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question does not belong to this attempt");
        }

        Test test = testRepository.findByIdWithQuestions(attemptQuestion.getTestAttempt().getTestId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found"));

        validateDurationForAnswer(attemptQuestion.getTestAttempt(), test);

        if (isNumericalQuestion(attemptQuestion.getQuestion())) {
            String normalizedNumericalAnswer = normalizeNumericalAnswer(numericalAnswer);
            if (normalizedNumericalAnswer == null) {
                if (updateRunningScore) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "numericalAnswer is required");
                }
                return clearStoredResponse(attemptQuestion);
            }

            attemptQuestion.setSelectedOptionIds(List.of());
            attemptQuestion.setSelectedOptionId(null);
            attemptQuestion.setNumericalAnswer(normalizedNumericalAnswer);
            attemptQuestion.setCorrect(
                    isNumericalAnswerCorrect(attemptQuestion.getQuestion(), normalizedNumericalAnswer));

            if (updateRunningScore && test.getTestType() == TestType.PRACTICE) {
                updatePracticeRunningScore(attemptQuestion.getTestAttempt().getId());
            }

            return attemptQuestionRepository.save(attemptQuestion);
        }
        if (attemptQuestion.getQuestion() == null
                || attemptQuestion.getQuestion().getOptions() == null
                || attemptQuestion.getQuestion().getOptions().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question options not found");
        }

        List<Long> normalizedSelections = normalizeSelectedOptionIds(selectedOptionIds);
        if (normalizedSelections.isEmpty()) {
            if (updateRunningScore) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "selectedOptionId is required");
            }
            return clearStoredResponse(attemptQuestion);
        }

        validateSelectedOptionsBelongToQuestion(attemptQuestion.getQuestion(), normalizedSelections);

        boolean multiSelect = isMultiSelectQuestion(attemptQuestion.getQuestion());
        List<Long> effectiveSelections = multiSelect
                ? normalizedSelections
                : List.of(normalizedSelections.get(0));

        attemptQuestion.setSelectedOptionIds(effectiveSelections);
        attemptQuestion.setSelectedOptionId(effectiveSelections.isEmpty() ? null : effectiveSelections.get(0));
        attemptQuestion.setNumericalAnswer(null);
        attemptQuestion.setCorrect(isAnswerCorrect(attemptQuestion));

        if (updateRunningScore && test.getTestType() == TestType.PRACTICE) {
            updatePracticeRunningScore(attemptQuestion.getTestAttempt().getId());
        }

        return attemptQuestionRepository.save(attemptQuestion);
    }

    @Transactional
    // Purpose: Handles the submitTest operation for this feature.
    // Inputs: Long attemptId, SubmitTestRequest request
    // Output: TestAttempt
    public TestAttempt submitTest(Long attemptId, SubmitTestRequest request) {
        TestAttempt attempt = testAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attempt not found"));

        Test test = testRepository.findByIdWithQuestions(attempt.getTestId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found"));
        validateDurationForSubmission(attempt, test);

        if (request != null && request.getAnswers() != null) {
            for (SubmitTestRequest.SubmittedAnswer answer : request.getAnswers()) {
                if (answer == null || answer.getAttemptQuestionId() == null) {
                    continue;
                }
                applySubmittedAnswer(
                        attemptId,
                        answer.getAttemptQuestionId(),
                        answer.getSelectedOptionIds() != null && !answer.getSelectedOptionIds().isEmpty()
                                ? answer.getSelectedOptionIds()
                                : (answer.getSelectedOptionId() == null
                                    ? List.of()
                                    : List.of(answer.getSelectedOptionId())),
                        answer.getNumericalAnswer(),
                        false
                );
            }
        }

        return evaluateAndSubmitAttempt(attemptId);
    }

    // Purpose: Handles the submitTest operation for this feature.
    // Inputs: Long attemptId
    // Output: TestAttempt
    public TestAttempt submitTest(Long attemptId) {
        return submitTest(attemptId, null);
    }

    @Transactional(readOnly = true)
    // Purpose: Handles the getAttemptHistory operation for this feature.
    // Inputs: CustomUserDetails userDetails
    // Output: List<TestAttempt>
    public List<TestAttempt> getAttemptHistory(CustomUserDetails userDetails) {
        Long studentId = resolveActiveStudentId(userDetails);
        List<TestAttempt> attempts = testAttemptRepository.findAllByStudentIdWithQuestions(studentId);
        attempts.forEach(this::populateAttemptDuration);
        return attempts;
    }

    @Transactional(readOnly = true)
    // Purpose: Handles the getAttemptHistoryByType operation for this feature.
    // Inputs: CustomUserDetails userDetails, TestType testType
    // Output: List<TestAttempt>
    public List<TestAttempt> getAttemptHistoryByType(CustomUserDetails userDetails, TestType testType) {
        Long studentId = resolveActiveStudentId(userDetails);
        if (testType == null) {
            return getAttemptHistory(userDetails);
        }
        List<TestAttempt> attempts = testAttemptRepository.findAllByStudentIdAndTestTypeIdWithQuestions(
                studentId,
                mapTestTypeId(testType)
        );
        attempts.forEach(this::populateAttemptDuration);
        return attempts;
    }

    @Transactional(readOnly = true)
    // Purpose: Returns a lightweight recent attempt list for the student dashboard.
    // Inputs: CustomUserDetails userDetails, TestType testType, int limit
    // Output: List<StudentAttemptSummaryResponse>
    public List<StudentAttemptSummaryResponse> getRecentAttemptHistoryByType(
            CustomUserDetails userDetails,
            TestType testType,
            int limit) {

        Long studentId = resolveActiveStudentId(userDetails);
        int safeLimit = Math.max(1, Math.min(limit, 20));

        return testAttemptRepository
                .findRecentByStudentIdAndTestTypeId(studentId, mapTestTypeId(testType), PageRequest.of(0, safeLimit))
                .stream()
                .map(view -> {
                    StudentAttemptSummaryResponse response = new StudentAttemptSummaryResponse();
                    response.setAttemptId(view.getAttemptId());
                    response.setTestId(view.getTestId());
                    response.setTestName(view.getTestName());
                    response.setTotalQuestions(view.getTotalQuestions());
                    response.setTotalMarks(view.getTotalMarks());
                    response.setScore(view.getScore() == null ? null : view.getScore().intValue());
                    response.setCompletedAt(view.getCompletedAt());
                    response.setAttemptNumber(view.getAttemptNumber());
                    return response;
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    // Purpose: Handles the getQuestionsForAttempt operation for this feature.
    // Inputs: Long attemptId
    // Output: List<TestAttemptQuestion>
    public List<TestAttemptQuestion> getQuestionsForAttempt(Long attemptId) {
        List<TestAttemptQuestion> questions = attemptQuestionRepository.findDetailedByTestAttemptId(attemptId);
        TestAttempt attempt = testAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attempt not found"));
        Test test = testRepository.findByIdWithQuestions(attempt.getTestId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found"));

        if (test.getTestType() == TestType.CUSTOM) {
            questions.forEach(q -> q.setHint(null));
        }
        return questions;
    }

    // Purpose: Builds the student-facing attempt response without exposing exam-writing-only restricted fields.
    // Inputs: TestAttempt attempt
    // Output: Object
    public Object toStudentAttemptResponse(TestAttempt attempt) {
        if (!shouldSanitizeExamWritingAttempt(attempt)) {
            return attempt;
        }

        return ExamWritingAttemptResponse.from(attempt);
    }

    // Purpose: Handles the getHint operation for this feature.
    // Inputs: Long attemptQuestionId
    // Output: String
    public String getHint(Long attemptQuestionId) {
        TestAttemptQuestion question = attemptQuestionRepository.findById(attemptQuestionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attempt question not found"));
        rejectHintForCustom(question);
        return question.getHint();
    }

    // Purpose: Handles the getHint operation for this feature.
    // Inputs: Long attemptId, Long attemptQuestionId
    // Output: String
    public String getHint(Long attemptId, Long attemptQuestionId) {
        TestAttemptQuestion question = attemptQuestionRepository.findById(attemptQuestionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attempt question not found"));

        if (question.getTestAttempt() == null || !attemptId.equals(question.getTestAttempt().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Attempt question not found for this attempt");
        }
        rejectHintForCustom(question);

        return question.getHint();
    }

    // Purpose: Handles the validateDurationForAnswer operation for this feature.
    // Inputs: TestAttempt attempt, Test test
    // Output: void
    private void validateDurationForAnswer(TestAttempt attempt, Test test) {
        validateScheduledWindowForRunningTest(test);
        Integer durationMinutes = test.getDurationMinutes();
        if (durationMinutes == null || attempt.getStartedAt() == null) {
            return;
        }
        LocalDateTime allowedUntil = attempt.getStartedAt().plusMinutes(durationMinutes);
        if (LocalDateTime.now().isAfter(allowedUntil)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Time limit exceeded for this test");
        }
    }

    // Purpose: Handles the validateDurationForSubmission operation for this feature.
    // Inputs: TestAttempt attempt, Test test
    // Output: void
    private void validateDurationForSubmission(TestAttempt attempt, Test test) {
        validateScheduledWindowForRunningTest(test);
        Integer durationMinutes = test.getDurationMinutes();
        if (durationMinutes == null || attempt.getStartedAt() == null) {
            return;
        }
        LocalDateTime allowedUntil = attempt.getStartedAt().plusMinutes(durationMinutes);
        if (LocalDateTime.now().isAfter(allowedUntil)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot submit after timer expires");
        }
    }

    // Purpose: Handles the updatePracticeRunningScore operation for this feature.
    // Inputs: Long attemptId
    // Output: void
    private void updatePracticeRunningScore(Long attemptId) {
        List<TestAttemptQuestion> questions = attemptQuestionRepository.findDetailedByTestAttemptId(attemptId);
        int runningScore = questions.stream()
                .filter(TestAttemptQuestion::isCorrect)
                .mapToInt(q -> {
                    Integer marks = q.getQuestion() != null ? q.getQuestion().getMarks() : null;
                    return marks != null ? marks : 1;
                })
                .sum();

        TestAttempt attempt = testAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attempt not found"));
        attempt.setScore(runningScore);
        testAttemptRepository.save(attempt);
    }

    // Purpose: Handles the evaluateAndSubmitAttempt operation for this feature.
    // Inputs: Long attemptId
    // Output: TestAttempt
    private TestAttempt evaluateAndSubmitAttempt(Long attemptId) {
        TestAttempt attempt = testAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attempt not found"));

        List<TestAttemptQuestion> questions = attemptQuestionRepository.findDetailedByTestAttemptId(attemptId);

        for (TestAttemptQuestion question : questions) {
            boolean correct = isNumericalQuestion(question.getQuestion())
                    ? question.isCorrect()
                    : isAnswerCorrect(question);
            question.setCorrect(correct);
            question.setMarksObtained(question.isCorrect()
                    ? (question.getQuestion() != null && question.getQuestion().getMarks() != null
                    ? question.getQuestion().getMarks() : 1)
                    : 0);
        }
        attemptQuestionRepository.saveAll(questions);

        int score = questions.stream()
                .filter(TestAttemptQuestion::isCorrect)
                .mapToInt(q -> {
                    Integer marks = q.getQuestion() != null ? q.getQuestion().getMarks() : null;
                    return marks != null ? marks : 1;
                })
                .sum();

        attempt.setScore(score);
        attempt.setStatus(Status.SUBMITTED);
        attempt.setCompletedAt(LocalDateTime.now());

        return testAttemptRepository.save(attempt);
    }

    // Purpose: Handles the isAnswerCorrect operation for this feature.
    // Inputs: TestAttemptQuestion attemptQuestion
    // Output: boolean
    private boolean isAnswerCorrect(TestAttemptQuestion attemptQuestion) {
        if (attemptQuestion.getQuestion() == null
                || attemptQuestion.getQuestion().getOptions() == null
                || attemptQuestion.getQuestion().getOptions().isEmpty()) {
            return false;
        }

        if (isMultiSelectQuestion(attemptQuestion.getQuestion())) {
            Set<Long> selected = normalizeSelectedOptionIds(attemptQuestion.getSelectedOptionIds()).stream()
                    .collect(Collectors.toCollection(LinkedHashSet::new));
            Set<Long> correct = attemptQuestion.getQuestion().getOptions().stream()
                    .filter(QuestionOption::isCorrect)
                    .map(QuestionOption::getId)
                    .filter(id -> id != null)
                    .collect(Collectors.toCollection(LinkedHashSet::new));
            return !correct.isEmpty() && selected.equals(correct);
        }

        if (attemptQuestion.getSelectedOptionId() == null) {
            return false;
        }

        for (QuestionOption option : attemptQuestion.getQuestion().getOptions()) {
            if (option.getId() != null
                    && option.getId().equals(attemptQuestion.getSelectedOptionId())
                    && option.isCorrect()) {
                return true;
            }
        }
        return false;
    }

    private TestAttemptQuestion clearStoredResponse(TestAttemptQuestion attemptQuestion) {
        attemptQuestion.setSelectedOptionIds(List.of());
        attemptQuestion.setSelectedOptionId(null);
        attemptQuestion.setNumericalAnswer(null);
        attemptQuestion.setCorrect(false);
        attemptQuestion.setMarksObtained(null);
        return attemptQuestionRepository.save(attemptQuestion);
    }

    private boolean isMultiSelectQuestion(com.interactive_learning_portal.backend.testgeneration.entity.Question question) {
        if (question == null || question.getQuestionType() == null) {
            return false;
        }
        return "MSQ".equalsIgnoreCase(question.getQuestionType());
    }

    private boolean isNumericalQuestion(com.interactive_learning_portal.backend.testgeneration.entity.Question question) {
        if (question == null || question.getQuestionType() == null) {
            return false;
        }
        String type = question.getQuestionType().trim().toUpperCase();
        return "NAT".equals(type) || "NUMERICAL".equals(type);
    }

    private List<Long> normalizeSelectedOptionIds(List<Long> selectedOptionIds) {
        if (selectedOptionIds == null) {
            return List.of();
        }
        return selectedOptionIds.stream()
                .filter(id -> id != null && id > 0)
                .distinct()
                .collect(Collectors.toList());
    }

    private String normalizeNumericalAnswer(String numericalAnswer) {
        if (numericalAnswer == null) {
            return null;
        }

        String normalized = numericalAnswer.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private boolean isNumericalAnswerCorrect(
            com.interactive_learning_portal.backend.testgeneration.entity.Question question,
            String numericalAnswer) {
        if (question == null || question.getNumericalMin() == null || question.getNumericalMax() == null) {
            return false;
        }

        try {
            BigDecimal submitted = new BigDecimal(numericalAnswer.trim());
            BigDecimal minimum = BigDecimal.valueOf(question.getNumericalMin());
            BigDecimal maximum = BigDecimal.valueOf(question.getNumericalMax());
            return submitted.compareTo(minimum) >= 0 && submitted.compareTo(maximum) <= 0;
        } catch (NumberFormatException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid numericalAnswer");
        }
    }

    private void validateSelectedOptionsBelongToQuestion(
            com.interactive_learning_portal.backend.testgeneration.entity.Question question,
            List<Long> selectedOptionIds) {
        if (question == null || question.getOptions() == null || question.getOptions().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question options not found");
        }

        Set<Long> availableOptionIds = question.getOptions().stream()
                .map(QuestionOption::getId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());

        for (Long selectedOptionId : selectedOptionIds) {
            if (!availableOptionIds.contains(selectedOptionId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected option does not belong to this question");
            }
        }
    }

    // Purpose: Handles the rejectHintForCustom operation for this feature.
    // Inputs: TestAttemptQuestion question
    // Output: void
    private void rejectHintForCustom(TestAttemptQuestion question) {
        if (question.getTestAttempt() == null) {
            return;
        }
        Long testId = question.getTestAttempt().getTestId();
        if (testId == null) {
            return;
        }
        Test test = testRepository.findByIdWithQuestions(testId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found"));
        if (test.getTestType() == TestType.CUSTOM) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hints are not available for custom tests");
        }
    }

    // Purpose: Handles the resolveActiveStudentId operation for this feature.
    // Inputs: None
    // Output: Long
    private Long resolveActiveStudentId(CustomUserDetails userDetails) {
        if (userDetails == null || userDetails.getId() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }

        Student student = studentRepository.findByUserId(userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Student profile not found for the logged in user"));
        return student.getId();
    }

    private Long mapTestTypeId(TestType testType) {
        return switch (testType) {
            case PRACTICE -> 1L;
            case CUSTOM -> 2L;
            case EXAM -> 3L;
        };
    }

    private boolean shouldSanitizeExamWritingAttempt(TestAttempt attempt) {
        if (attempt == null || attempt.getTestId() == null || attempt.getStatus() != Status.IN_PROGRESS) {
            return false;
        }

        Test test = testRepository.findById(attempt.getTestId()).orElse(null);
        return test != null && test.getTestType() == TestType.EXAM;
    }

    private void populateAttemptDuration(TestAttempt attempt) {
        if (attempt == null || attempt.getTestId() == null) {
            return;
        }
        Test test = testRepository.findById(attempt.getTestId()).orElse(null);
        if (test != null) {
            attempt.setDurationMinutes(test.getDurationMinutes());
        }
    }

    private void validateScheduledWindowForStart(Test test) {
        if (test == null || test.getTestType() != TestType.EXAM) {
            return;
        }
        if (test.getStatus() != Status.PUBLISHED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This scheduled test is not published yet");
        }
        validateScheduledWindowForRunningTest(test);
    }

    private void validateScheduledWindowForRunningTest(Test test) {
        if (test == null || test.getTestType() != TestType.EXAM || test.getId() == null) {
            return;
        }

        TestScheduleRepository.TestScheduleWindow schedule = testScheduleRepository.findByTestId(test.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "This scheduled test is missing its start and end time"
                ));

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(schedule.startTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This scheduled test has not started yet");
        }
        if (now.isAfter(schedule.endTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This scheduled test has already ended");
        }
    }
}
