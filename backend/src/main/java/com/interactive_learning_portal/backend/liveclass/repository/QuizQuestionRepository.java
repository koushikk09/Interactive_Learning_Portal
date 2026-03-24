/**
 * Author: B Tejaswini
 * Description: Spring Data repository for liveclass persistence.
 */

package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Feature: Liveclass module component
public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {

// Section: Fields and dependencies

    // Fetch all questions of a quiz
/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long quizId
 * Output: List<QuizQuestion>
 */
    List<QuizQuestion> findByQuiz_Id(Long quizId);
}


