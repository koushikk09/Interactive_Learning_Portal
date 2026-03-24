/**
 * Author: B Tejaswini
 * Description: Spring Data repository for liveclass persistence.
 */

package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.QuizOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Feature: Liveclass module component
public interface QuizOptionRepository extends JpaRepository<QuizOption, Long> {

// Section: Fields and dependencies

    // Fetch all options for a question
/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long questionId
 * Output: List<QuizOption>
 */
    List<QuizOption> findByQuestion_Id(Long questionId);

    // Fetch correct option for a question
/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long questionId
 * Output: QuizOption
 */
    QuizOption findByQuestion_IdAndIsCorrectTrue(Long questionId);
}


