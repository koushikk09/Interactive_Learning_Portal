package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.liveclass.dto.request.AddQuestionRequest;
import com.interactive_learning_portal.backend.liveclass.dto.request.CreateQuizRequest;
import com.interactive_learning_portal.backend.liveclass.dto.response.OptionResponse;
import com.interactive_learning_portal.backend.liveclass.dto.response.QuestionResponse;
import com.interactive_learning_portal.backend.liveclass.dto.response.QuizResponse;
import com.interactive_learning_portal.backend.liveclass.entity.Quiz;
import com.interactive_learning_portal.backend.liveclass.entity.QuizOption;
import com.interactive_learning_portal.backend.liveclass.entity.QuizQuestion;
import com.interactive_learning_portal.backend.liveclass.repository.LiveClassRepository;
import com.interactive_learning_portal.backend.liveclass.repository.QuizOptionRepository;
import com.interactive_learning_portal.backend.liveclass.repository.QuizQuestionRepository;
import com.interactive_learning_portal.backend.liveclass.repository.QuizRepository;
import jakarta.transaction.Transactional;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class QuizServiceImpl implements QuizService {

    private final QuizRepository quizRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final QuizOptionRepository quizOptionRepository;
    private final LiveClassRepository liveClassRepository;

    public QuizServiceImpl(
            QuizRepository quizRepository,
            QuizQuestionRepository quizQuestionRepository,
            QuizOptionRepository quizOptionRepository,
            LiveClassRepository liveClassRepository
    ) {
        this.quizRepository = quizRepository;
        this.quizQuestionRepository = quizQuestionRepository;
        this.quizOptionRepository = quizOptionRepository;
        this.liveClassRepository = liveClassRepository;
    }

    @Override
    public Quiz createQuiz(Long classId, Long teacherId, CreateQuizRequest request) {
        requireLiveClass(classId);
        Quiz quiz = quizRepository.findTopByLiveClass_IdOrderByIdDesc(classId)
                .orElseGet(Quiz::new);

        quiz.setClassId(classId);
        quiz.setTeacherId(teacherId);
        quiz.setTitle(request.getTitle());
        quiz.setTotalMarks(request.getTotalMarks() == null ? 0 : request.getTotalMarks());
        quiz.setDurationMinutes(request.getDurationMinutes());
        quiz.setIsActive(false);
        quiz.setLiveClassEnded(false);

        try {
            return quizRepository.save(quiz);
        } catch (DataIntegrityViolationException ex) {
            Quiz existingQuiz = quizRepository.findTopByLiveClass_IdOrderByIdDesc(classId)
                    .orElseThrow(() -> ex);
            existingQuiz.setTeacherId(teacherId);
            existingQuiz.setTitle(request.getTitle());
            existingQuiz.setTotalMarks(request.getTotalMarks() == null ? 0 : request.getTotalMarks());
            existingQuiz.setDurationMinutes(request.getDurationMinutes());
            return quizRepository.save(existingQuiz);
        }
    }

    @Override
    public QuizQuestion addQuestion(Long quizId, AddQuestionRequest request) {

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new NoSuchElementException("Quiz not found"));
        requireLiveClass(quiz.getClassId());

        if (Boolean.TRUE.equals(quiz.getIsActive())) {
            throw new SecurityException("Cannot add questions after quiz is activated");
        }

        if (request.getOptions().size() < 2) {
            throw new IllegalArgumentException("At least 2 options are required");
        }

        long correctCount = request.getOptions().stream()
                .filter(o -> Boolean.TRUE.equals(o.getIsCorrect()))
                .count();

        if (correctCount != 1) {
            throw new IllegalArgumentException("Exactly ONE option must be correct");
        }

        QuizQuestion question = new QuizQuestion();
        question.setQuiz(quiz);
        question.setQuestionText(request.getQuestionText());
        question.setQuestionType(request.getQuestionType());
        question.setMarks(request.getMarks());

        QuizQuestion savedQuestion = quizQuestionRepository.save(question);

        request.getOptions().forEach(opt -> {
            QuizOption option = new QuizOption();
            option.setQuestion(savedQuestion);
            option.setOptionText(opt.getOptionText());
            option.setIsCorrect(opt.getIsCorrect());
            quizOptionRepository.save(option);
        });

        return savedQuestion;
    }

    @Override
    public void activateQuiz(Long quizId) {

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new NoSuchElementException("Quiz not found"));
        requireLiveClass(quiz.getClassId());

        if (!Boolean.TRUE.equals(quiz.getLiveClassEnded())) {
            quiz.setLiveClassEnded(true);
        }

        List<QuizQuestion> questions = quizQuestionRepository.findByQuiz_Id(quizId);
        if (questions.isEmpty()) {
            throw new IllegalArgumentException("Add at least one question before activation");
        }

        int calculatedTotal = questions.stream().mapToInt(QuizQuestion::getMarks).sum();
        quiz.setTotalMarks(calculatedTotal);
        quiz.setIsActive(true);
        quizRepository.save(quiz);
    }

    @Override
    public void markLiveClassEnded(Long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new NoSuchElementException("Quiz not found"));
        requireLiveClass(quiz.getClassId());
        quiz.setLiveClassEnded(true);
        quizRepository.save(quiz);
    }

    @Override
    public List<QuestionResponse> getQuizQuestionsForTeacher(Long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new NoSuchElementException("Quiz not found"));
        requireLiveClass(quiz.getClassId());
        return buildQuestionResponses(quizId);
    }

    @Override
    public List<QuizResponse> getActiveQuizzesByClass(Long classId) {
        return quizRepository.findByLiveClass_IdOrderByCreatedAtDesc(classId)
                .stream()
                .sorted(Comparator.comparing(Quiz::getCreatedAt).reversed())
                .map(this::toQuizResponse)
                .toList();
    }

    @Override
    public List<QuestionResponse> getQuizQuestionsForStudent(Long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new NoSuchElementException("Quiz not found"));
        requireLiveClass(quiz.getClassId());
        return buildQuestionResponses(quizId);
    }

    private List<QuestionResponse> buildQuestionResponses(Long quizId) {
        List<QuizQuestion> questions = quizQuestionRepository.findByQuiz_Id(quizId);
        if (questions.isEmpty()) {
            throw new IllegalArgumentException("Quiz has no questions");
        }

        List<Long> questionIds = questions.stream().map(QuizQuestion::getQuestionId).toList();
        Map<Long, List<QuizOption>> optionsByQuestion = questionIds.stream()
                .collect(Collectors.toMap(
                        qid -> qid,
                        quizOptionRepository::findByQuestion_Id
                ));

        return questions.stream().map(question -> {
            QuestionResponse response = new QuestionResponse();
            response.setQuestionId(question.getQuestionId());
            response.setQuestionText(question.getQuestionText());
            response.setQuestionType(question.getQuestionType());
            response.setMarks(question.getMarks());
            response.setOptions(optionsByQuestion.getOrDefault(question.getQuestionId(), List.of())
                    .stream()
                    .map(option -> {
                        OptionResponse optionResponse = new OptionResponse();
                        optionResponse.setOptionId(option.getOptionId());
                        optionResponse.setOptionText(option.getOptionText());
                        return optionResponse;
                    })
                    .toList());
            return response;
        }).toList();
    }

    private QuizResponse toQuizResponse(Quiz quiz) {
        QuizResponse response = new QuizResponse();
        response.setQuizId(quiz.getQuizId());
        response.setTitle(quiz.getTitle());
        response.setTotalMarks(quiz.getTotalMarks());
        response.setDurationMinutes(quiz.getDurationMinutes());
        response.setActive(Boolean.TRUE.equals(quiz.getIsActive()));
        return response;
    }

    private void requireLiveClass(Long classId) {
        if (classId == null) {
            throw new IllegalStateException("Quiz is not mapped to a live class");
        }
        if (!liveClassRepository.existsById(classId)) {
            throw new IllegalStateException("Live class not found for quiz");
        }
    }
}
