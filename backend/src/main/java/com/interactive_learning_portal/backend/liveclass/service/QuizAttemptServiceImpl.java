/**
 * Author: B Tejaswini
 * Description: Contains business logic for liveclass features.
 */

package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.liveclass.dto.request.SubmitQuizRequest;
import com.interactive_learning_portal.backend.liveclass.dto.response.QuizResultResponse;
import com.interactive_learning_portal.backend.liveclass.dto.response.QuizScoreResponse;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.entity.Quiz;
import com.interactive_learning_portal.backend.liveclass.entity.QuizAnswer;
import com.interactive_learning_portal.backend.liveclass.entity.QuizAttempt;
import com.interactive_learning_portal.backend.liveclass.entity.QuizOption;
import com.interactive_learning_portal.backend.liveclass.entity.QuizQuestion;
import com.interactive_learning_portal.backend.liveclass.repository.LiveClassRepository;
import com.interactive_learning_portal.backend.liveclass.repository.QuizAnswerRepository;
import com.interactive_learning_portal.backend.liveclass.repository.QuizAttemptRepository;
import com.interactive_learning_portal.backend.liveclass.repository.QuizOptionRepository;
import com.interactive_learning_portal.backend.liveclass.repository.QuizQuestionRepository;
import com.interactive_learning_portal.backend.liveclass.repository.QuizRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
@Transactional
// Feature: Liveclass module component
public class QuizAttemptServiceImpl implements QuizAttemptService {

// Section: Fields and dependencies

    private final QuizRepository quizRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final QuizOptionRepository quizOptionRepository;
    private final QuizAnswerRepository quizAnswerRepository;
    private final LiveClassRepository liveClassRepository;
    private final AttendanceService attendanceService;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: QuizRepository quizRepository, QuizAttemptRepository quizAttemptRepository, QuizQuestionRepository quizQuestionRepository, QuizOptionRepository quizOptionRepository, QuizAnswerRepository quizAnswerRepository, LiveClassRepository liveClassRepository, AttendanceService attendanceService
 * Output: Instance of class
 */
    public QuizAttemptServiceImpl(
            QuizRepository quizRepository,
            QuizAttemptRepository quizAttemptRepository,
            QuizQuestionRepository quizQuestionRepository,
            QuizOptionRepository quizOptionRepository,
            QuizAnswerRepository quizAnswerRepository,
            LiveClassRepository liveClassRepository,
            AttendanceService attendanceService
    ) {
        this.quizRepository = quizRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.quizQuestionRepository = quizQuestionRepository;
        this.quizOptionRepository = quizOptionRepository;
        this.quizAnswerRepository = quizAnswerRepository;
        this.liveClassRepository = liveClassRepository;
        this.attendanceService = attendanceService;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long quizId, Long studentId
 * Output: QuizAttempt
 */
    @Override
    public QuizAttempt startQuiz(Long quizId, Long studentId) {

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new NoSuchElementException("Quiz not found"));
        List<QuizQuestion> questions = quizQuestionRepository.findByQuiz_Id(quizId);
        if (questions.isEmpty()) {
            throw new IllegalArgumentException("Quiz has no questions");
        }

        if (quizAttemptRepository.existsByQuiz_IdAndStudent_Id(quizId, studentId)) {
            throw new IllegalStateException("Quiz already attempted");
        }

        LiveClass liveClassForQuiz = resolveLiveClassForQuiz(quiz);
        boolean eligible = attendanceService.isEligibleForQuiz(liveClassForQuiz.getId(), studentId);
        if (!eligible) {
            throw new IllegalStateException("Student is not eligible for quiz: attendance is below 50% of class duration");
        }

        QuizAttempt attempt = new QuizAttempt();
        attempt.setQuiz(quiz);
        attempt.setStudentId(studentId);
        attempt.setScore(0);
        attempt.setSubmittedAt(null);
        return quizAttemptRepository.save(attempt);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long attemptId, SubmitQuizRequest request
 * Output: QuizResultResponse
 */
    @Override
    public QuizResultResponse submitQuiz(Long attemptId, SubmitQuizRequest request) {

        QuizAttempt attempt = quizAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new NoSuchElementException("Attempt not found"));

        if (attempt.getSubmittedAt() != null) {
            throw new IllegalStateException("Quiz already submitted");
        }

        Quiz quiz = quizRepository.findById(attempt.getQuizId())
                .orElseThrow(() -> new NoSuchElementException("Quiz not found"));

        if (attempt.getStartedAt() != null && quiz.getDurationMinutes() != null && quiz.getDurationMinutes() > 0) {
            LocalDateTime submissionDeadline = attempt.getStartedAt()
                    .plusMinutes(quiz.getDurationMinutes());
            if (LocalDateTime.now().isAfter(submissionDeadline)) {
                throw new IllegalArgumentException("Quiz time is over. Submission window closed.");
            }
        }

        List<QuizQuestion> questions = quizQuestionRepository.findByQuiz_Id(attempt.getQuizId());
        if (questions.isEmpty()) {
            throw new IllegalArgumentException("Quiz has no questions");
        }

        int score = 0;
        Set<Long> answeredQuestionIds = new HashSet<>();
        List<SubmitQuizRequest.Answer> answers = request.getAnswers() == null
                ? Collections.emptyList()
                : request.getAnswers();

        for (SubmitQuizRequest.Answer answerDto : answers) {
            if (!answeredQuestionIds.add(answerDto.getQuestionId())) {
                throw new IllegalArgumentException("Duplicate answer for question: " + answerDto.getQuestionId());
            }

            QuizQuestion question = questions.stream()
                    .filter(q -> q.getQuestionId().equals(answerDto.getQuestionId()))
                    .findFirst()
                    .orElseThrow(() -> new NoSuchElementException("Question not found"));

            QuizOption option = quizOptionRepository.findById(answerDto.getSelectedOptionId())
                    .orElseThrow(() -> new NoSuchElementException("Option not found"));

            if (option.getQuestion() == null || !option.getQuestion().getId().equals(question.getQuestionId())) {
                throw new IllegalArgumentException("Option does not belong to question");
            }

            boolean isCorrect = Boolean.TRUE.equals(option.getIsCorrect());
            if (isCorrect) {
                score += question.getMarks();
            }

            QuizAnswer answer = new QuizAnswer();
            answer.setAttempt(attempt);
            answer.setQuestion(question);
            answer.setSelectedOption(option);
            answer.setIsCorrect(isCorrect);
            quizAnswerRepository.save(answer);
        }

        attempt.setScore(score);
        attempt.setSubmittedAt(LocalDateTime.now());
        quizAttemptRepository.save(attempt);

        int totalMarks = resolveTotalMarks(quiz, questions);
        double percentage = totalMarks > 0 ? (score * 100.0) / totalMarks : 0.0;

        QuizResultResponse response = new QuizResultResponse();
        response.setAttemptId(attemptId);
        response.setQuizId(quiz.getId());
        response.setStudentId(attempt.getStudentId());
        response.setScore(score);
        response.setTotalMarks(totalMarks);
        response.setPercentage(percentage);
        response.setSubmittedAt(attempt.getSubmittedAt());
        return response;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long liveClassId, Long studentId
 * Output: QuizScoreResponse
 */
    @Override
    public QuizScoreResponse getScoreForStudent(Long liveClassId, Long studentId) {
        Quiz quiz = quizRepository.findTopByLiveClass_IdOrderByIdDesc(liveClassId)
                .orElseGet(() -> quizRepository.findTopByClassIdNative(liveClassId).orElse(null));
        if (quiz == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "Quiz not found for live class");
        }

        List<QuizQuestion> questions = quizQuestionRepository.findByQuiz_Id(quiz.getId());
        int totalMarks = resolveTotalMarks(quiz, questions);

        var attemptOpt = quizAttemptRepository.findByQuiz_IdAndStudent_Id(quiz.getId(), studentId);
        if (attemptOpt.isEmpty()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "Quiz attempt not found for student");
        }
        int score = attemptOpt.get().getScore() == null ? 0 : attemptOpt.get().getScore();

        double percentage = totalMarks > 0 ? (score * 100.0) / totalMarks : 0.0;

        QuizScoreResponse response = new QuizScoreResponse();
        response.setLiveClassId(liveClassId);
        response.setStudentId(studentId);
        response.setQuizId(quiz.getId());
        response.setScore(score);
        response.setTotalMarks(totalMarks);
        response.setPercentage(percentage);
        return response;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Quiz quiz
 * Output: LiveClass
 */
    private LiveClass resolveLiveClassForQuiz(Quiz quiz) {
        if (quiz.getLiveClass() != null) {
            return quiz.getLiveClass();
        }

        Long classId = quiz.getClassId();
        if (classId == null) {
            throw new IllegalStateException("Quiz is not mapped to a live class");
        }

        return liveClassRepository
                .findById(classId)
                .orElseThrow(() -> new IllegalStateException("Live class not found for quiz"));
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Quiz quiz, List<QuizQuestion> questions
 * Output: int
 */
    private int resolveTotalMarks(Quiz quiz, List<QuizQuestion> questions) {
        Integer totalMarks = quiz.getTotalMarks();
        if (totalMarks != null && totalMarks > 0) {
            return totalMarks;
        }
        return questions == null ? 0 : questions.stream().mapToInt(QuizQuestion::getMarks).sum();
    }
}
