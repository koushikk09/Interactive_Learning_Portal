/**
 * Author: B Tejaswini
 * Description: Spring Data repository for liveclass persistence.
 */

package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.QuizAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Feature: Liveclass module component
public interface QuizAnswerRepository extends JpaRepository<QuizAnswer, Long> {

// Section: Fields and dependencies

    // Fetch all answers for an attempt
/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long attemptId
 * Output: List<QuizAnswer>
 */
    List<QuizAnswer> findByAttempt_Id(Long attemptId);
}


