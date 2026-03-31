/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Contains business logic for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.interactive_learning_portal.backend.authnotes.entity.Student;
import com.interactive_learning_portal.backend.authnotes.repository.StudentRepository;
import com.interactive_learning_portal.backend.authnotes.service.CustomUserDetails;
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

@Service
public class TestAttemptService {

    private final TestAttemptRepository testAttemptRepository;
    private final TestAttemptQuestionRepository attemptQuestionRepository;
    private final TestRepository testRepository;
    private final StudentRepository studentRepository;
    private final JdbcTemplate jdbcTemplate;

    public TestAttemptService(
            TestAttemptRepository testAttemptRepository,
            TestAttemptQuestionRepository attemptQuestionRepository,
            TestRepository testRepository,
            StudentRepository studentRepository,
            JdbcTemplate jdbcTemplate) {

        this.testAttemptRepository = testAttemptRepository;
        this.attemptQuestionRepository = attemptQuestionRepository;
        this.testRepository = testRepository;
        this.studentRepository = studentRepository;
        this.jdbcTemplate = jdbcTemplate;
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
    // Inputs: Long attemptId, Long attemptQuestionId, Long selectedOptionId
    // Output: TestAttemptQuestion
    public TestAttemptQuestion submitAnswer(
            Long attemptId,
            Long attemptQuestionId,
            Long selectedOptionId) {

        return applySubmittedAnswer(attemptId, attemptQuestionId, selectedOptionId, true);
    }

    // Purpose: Handles the applySubmittedAnswer operation for this feature.
    // Inputs: Long attemptId, Long attemptQuestionId, Long selectedOptionId, boolean updateRunningScore
    // Output: TestAttemptQuestion
    private TestAttemptQuestion applySubmittedAnswer(
            Long attemptId,
            Long attemptQuestionId,
            Long selectedOptionId,
            boolean updateRunningScore) {

        TestAttemptQuestion attemptQuestion = attemptQuestionRepository.findById(attemptQuestionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attempt question not found"));

        if (attemptQuestion.getTestAttempt() == null || !attemptId.equals(attemptQuestion.getTestAttempt().getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question does not belong to this attempt");
        }

        Test test = testRepository.findByIdWithQuestions(attemptQuestion.getTestAttempt().getTestId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found"));

        validateDurationForAnswer(attemptQuestion.getTestAttempt(), test);

        if (attemptQuestion.getQuestion() == null
                || attemptQuestion.getQuestion().getOptions() == null
                || attemptQuestion.getQuestion().getOptions().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question options not found");
        }

        attemptQuestion.setSelectedOptionId(selectedOptionId);
        attemptQuestion.setCorrect(false);

        boolean optionFound = false;
        for (QuestionOption option : attemptQuestion.getQuestion().getOptions()) {
            if (option.getId() != null && option.getId().equals(selectedOptionId)) {
                if (updateRunningScore && test.getTestType() == TestType.PRACTICE) {
                    attemptQuestion.setCorrect(option.isCorrect());
                    updatePracticeRunningScore(attemptQuestion.getTestAttempt().getId());
                }
                optionFound = true;
                break;
            }
        }

        if (!optionFound) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected option does not belong to this question");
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
                        answer.getSelectedOptionId(),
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
            question.setCorrect(isAnswerCorrect(question));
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
        if (attemptQuestion.getSelectedOptionId() == null
                || attemptQuestion.getQuestion() == null
                || attemptQuestion.getQuestion().getOptions() == null) {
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
        if (userDetails != null && userDetails.getId() != null) {
            Student student = studentRepository.findByUserId(userDetails.getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.FORBIDDEN,
                            "Student profile not found for the logged in user"));
            return student.getId();
        }

        List<Long> studentIds = jdbcTemplate.query(
                "SELECT id FROM students ORDER BY id LIMIT 1",
                (rs, rowNum) -> rs.getLong("id")
        );
        if (studentIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No student found to start attempt");
        }
        return studentIds.get(0);
    }

    private Long mapTestTypeId(TestType testType) {
        return switch (testType) {
            case PRACTICE -> 1L;
            case CUSTOM -> 2L;
            case EXAM -> 3L;
        };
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
}
