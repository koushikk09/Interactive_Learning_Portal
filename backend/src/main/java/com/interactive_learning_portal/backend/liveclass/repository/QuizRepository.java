/**
 * Author: B Tejaswini
 * Description: Spring Data repository for liveclass persistence.
 */

package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.Quiz;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// Feature: Liveclass module component
public interface QuizRepository extends JpaRepository<Quiz, Long> {

// Section: Fields and dependencies

/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long classId
 * Output: List<Quiz>
 */
    List<Quiz> findByLiveClass_IdAndIsActiveTrue(Long classId);

/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long classId
 * Output: List<Quiz>
 */
    List<Quiz> findByLiveClass_IdOrderByCreatedAtDesc(Long classId);

/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long classId
 * Output: Optional<Quiz>
 */
    Optional<Quiz> findFirstByLiveClass_IdOrderByCreatedAtDesc(Long classId);

/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long classId
 * Output: Optional<Quiz>
 */
    Optional<Quiz> findTopByLiveClass_IdOrderByIdDesc(Long classId);

/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long classId
 * Output: Optional<Quiz>
 */
    @Query(value = "SELECT * FROM quizzes WHERE class_id = :classId ORDER BY quiz_id DESC LIMIT 1", nativeQuery = true)
    Optional<Quiz> findTopByClassIdNative(@Param("classId") Long classId);

/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long classId
 * Output: long
 */
    long countByLiveClass_Id(Long classId);

/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long classId
 * Output: long
 */
    long countByLiveClass_IdAndIsActiveTrue(Long classId);
}
