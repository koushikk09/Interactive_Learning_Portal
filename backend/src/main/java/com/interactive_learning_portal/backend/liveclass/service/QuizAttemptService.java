package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.liveclass.dto.request.SubmitQuizRequest;
import com.interactive_learning_portal.backend.liveclass.dto.response.QuizResultResponse;
import com.interactive_learning_portal.backend.liveclass.entity.QuizAttempt;

public interface QuizAttemptService {

    QuizAttempt startQuiz(Long quizId, Long studentId);

    QuizResultResponse submitQuiz(Long attemptId, SubmitQuizRequest request);
}


