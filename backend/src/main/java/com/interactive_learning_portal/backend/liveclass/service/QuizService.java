package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.liveclass.dto.request.AddQuestionRequest;
import com.interactive_learning_portal.backend.liveclass.dto.request.CreateQuizRequest;
import com.interactive_learning_portal.backend.liveclass.dto.response.QuestionResponse;
import com.interactive_learning_portal.backend.liveclass.dto.response.QuizResponse;
import com.interactive_learning_portal.backend.liveclass.entity.Quiz;
import com.interactive_learning_portal.backend.liveclass.entity.QuizQuestion;
import java.util.List;

public interface QuizService {

    Quiz createQuiz(Long classId, Long teacherId, CreateQuizRequest request);

    QuizQuestion addQuestion(Long quizId, AddQuestionRequest request);

    void activateQuiz(Long quizId);

    void markLiveClassEnded(Long quizId);

    List<QuestionResponse> getQuizQuestionsForTeacher(Long quizId);

    List<QuizResponse> getActiveQuizzesByClass(Long classId);

    List<QuestionResponse> getQuizQuestionsForStudent(Long quizId);
}


