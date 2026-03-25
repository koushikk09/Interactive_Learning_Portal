/**
 * Author: B Tejaswini
 * Description: Contains business logic for liveclass features.
 */

package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.liveclass.dto.request.SubmitQuizRequest;
import com.interactive_learning_portal.backend.liveclass.dto.response.QuizResultResponse;
import com.interactive_learning_portal.backend.liveclass.dto.response.QuizScoreResponse;
import com.interactive_learning_portal.backend.liveclass.entity.QuizAttempt;
import java.util.List;

// Feature: Liveclass module component
public interface QuizAttemptService {

// Section: Fields and dependencies

/**
 * Purpose: Starts quiz.
 * Inputs: Long quizId, Long studentId
 * Output: QuizAttempt
 */
    QuizAttempt startQuiz(Long quizId, Long studentId);

/**
 * Purpose: Submits quiz.
 * Inputs: Long attemptId, SubmitQuizRequest request
 * Output: QuizResultResponse
 */
    QuizResultResponse submitQuiz(Long attemptId, SubmitQuizRequest request);

/**
 * Purpose: Gets score for student.
 * Inputs: Long liveClassId, Long studentId
 * Output: QuizScoreResponse
 */
    QuizScoreResponse getScoreForStudent(Long liveClassId, Long studentId);
}


