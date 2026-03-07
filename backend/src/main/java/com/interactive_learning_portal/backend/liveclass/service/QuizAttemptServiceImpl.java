package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.liveclass.dto.request.SubmitQuizRequest;
import com.interactive_learning_portal.backend.liveclass.dto.response.QuizResultResponse;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.entity.Quiz;
import com.interactive_learning_portal.backend.liveclass.entity.QuizAnswer;
import com.interactive_learning_portal.backend.liveclass.entity.QuizAttempt;
import com.interactive_learning_portal.backend.liveclass.entity.QuizOption;
import com.interactive_learning_portal.backend.liveclass.entity.QuizQuestion;
import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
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
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class QuizAttemptServiceImpl implements QuizAttemptService {

    private final QuizRepository quizRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final QuizOptionRepository quizOptionRepository;
    private final QuizAnswerRepository quizAnswerRepository;
    private final LiveClassRepository liveClassRepository;
    private final AttendanceService attendanceService;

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

        QuizResultResponse response = new QuizResultResponse();
        response.setAttemptId(attemptId);
        response.setQuizId(quiz.getId());
        response.setStudentId(attempt.getStudentId());
        response.setScore(score);
        response.setSubmittedAt(attempt.getSubmittedAt());
        return response;
    }

    private LiveClass resolveLiveClassForQuiz(Quiz quiz) {
        Long classId = quiz.getClassId();
        if (classId == null) {
            throw new IllegalStateException("Quiz is not mapped to a class/course");
        }

        Optional<LiveClass> ongoing = liveClassRepository
                .findTopByCourse_IdAndStatusOrderByScheduledTimeDesc(classId, LiveClassStatus.ONGOING);
        if (ongoing.isPresent()) {
            return ongoing.get();
        }

        return liveClassRepository
                .findTopByCourse_IdAndStatusOrderByScheduledTimeDesc(classId, LiveClassStatus.COMPLETED)
                .orElseThrow(() -> new IllegalStateException("No completed/ongoing live class found for quiz class"));
    }
}
