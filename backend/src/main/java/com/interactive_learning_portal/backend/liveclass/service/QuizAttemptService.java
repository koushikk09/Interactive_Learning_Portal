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
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long quizId, Long studentId
 * Output: QuizAttempt
 */
    QuizAttempt startQuiz(Long quizId, Long studentId);

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long attemptId, SubmitQuizRequest request
 * Output: QuizResultResponse
 */
    QuizResultResponse submitQuiz(Long attemptId, SubmitQuizRequest request);

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long liveClassId, Long studentId
 * Output: QuizScoreResponse
 */
    QuizScoreResponse getScoreForStudent(Long liveClassId, Long studentId);
}


