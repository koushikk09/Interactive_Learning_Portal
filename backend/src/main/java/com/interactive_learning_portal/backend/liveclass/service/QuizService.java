/**
 * Author: B Tejaswini
 * Description: Contains business logic for liveclass features.
 */

package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.liveclass.dto.request.AddQuestionRequest;
import com.interactive_learning_portal.backend.liveclass.dto.request.CreateQuizRequest;
import com.interactive_learning_portal.backend.liveclass.dto.response.QuestionResponse;
import com.interactive_learning_portal.backend.liveclass.dto.response.QuizResponse;
import com.interactive_learning_portal.backend.liveclass.entity.Quiz;
import com.interactive_learning_portal.backend.liveclass.entity.QuizQuestion;
import java.util.List;

// Feature: Liveclass module component
public interface QuizService {

// Section: Fields and dependencies

/**
 * Purpose: Creates quiz.
 * Inputs: Long classId, Long teacherId, CreateQuizRequest request
 * Output: Quiz
 */
    Quiz createQuiz(Long classId, Long teacherId, CreateQuizRequest request);

/**
 * Purpose: Adds question.
 * Inputs: Long quizId, AddQuestionRequest request
 * Output: QuizQuestion
 */
    QuizQuestion addQuestion(Long quizId, AddQuestionRequest request);

/**
 * Purpose: Activates quiz.
 * Inputs: Long quizId
 * Output: void
 */
    void activateQuiz(Long quizId);

/**
 * Purpose: Marks live class ended.
 * Inputs: Long quizId
 * Output: void
 */
    void markLiveClassEnded(Long quizId);

/**
 * Purpose: Gets quiz questions for teacher.
 * Inputs: Long quizId
 * Output: List<QuestionResponse>
 */
    List<QuestionResponse> getQuizQuestionsForTeacher(Long quizId);

/**
 * Purpose: Gets active quizzes by class.
 * Inputs: Long classId
 * Output: List<QuizResponse>
 */
    List<QuizResponse> getActiveQuizzesByClass(Long classId);

/**
 * Purpose: Gets quiz questions for student.
 * Inputs: Long quizId
 * Output: List<QuestionResponse>
 */
    List<QuestionResponse> getQuizQuestionsForStudent(Long quizId);
}


