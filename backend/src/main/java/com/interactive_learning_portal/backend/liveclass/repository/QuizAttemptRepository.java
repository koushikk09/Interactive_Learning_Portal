/**
 * Author: B Tejaswini
 * Description: Spring Data repository for liveclass persistence.
 */

package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

// Feature: Liveclass module component
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

// Section: Fields and dependencies

    // Check if student already attempted quiz
/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long quizId, Long studentId
 * Output: boolean
 */
    boolean existsByQuiz_IdAndStudent_Id(Long quizId, Long studentId);

    // Fetch attempt by quiz & student
/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long quizId, Long studentId
 * Output: Optional<QuizAttempt>
 */
    Optional<QuizAttempt> findByQuiz_IdAndStudent_Id(Long quizId, Long studentId);

/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long quizId
 * Output: List<QuizAttempt>
 */
    List<QuizAttempt> findByQuiz_Id(Long quizId);
}


