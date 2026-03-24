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
 * Purpose: Finds by live class id and is active true.
 * Inputs: Long classId
 * Output: List<Quiz>
 */
    List<Quiz> findByLiveClass_IdAndIsActiveTrue(Long classId);

/**
 * Purpose: Finds by live class id order by created at desc.
 * Inputs: Long classId
 * Output: List<Quiz>
 */
    List<Quiz> findByLiveClass_IdOrderByCreatedAtDesc(Long classId);

/**
 * Purpose: Finds first by live class id order by created at desc.
 * Inputs: Long classId
 * Output: Optional<Quiz>
 */
    Optional<Quiz> findFirstByLiveClass_IdOrderByCreatedAtDesc(Long classId);

/**
 * Purpose: Finds top by live class id order by id desc.
 * Inputs: Long classId
 * Output: Optional<Quiz>
 */
    Optional<Quiz> findTopByLiveClass_IdOrderByIdDesc(Long classId);

/**
 * Purpose: Finds top by class id native.
 * Inputs: Long classId
 * Output: Optional<Quiz>
 */
    @Query(value = "SELECT * FROM quizzes WHERE class_id = :classId ORDER BY quiz_id DESC LIMIT 1", nativeQuery = true)
    Optional<Quiz> findTopByClassIdNative(@Param("classId") Long classId);

/**
 * Purpose: Counts by live class id.
 * Inputs: Long classId
 * Output: long
 */
    long countByLiveClass_Id(Long classId);

/**
 * Purpose: Counts by live class id and is active true.
 * Inputs: Long classId
 * Output: long
 */
    long countByLiveClass_IdAndIsActiveTrue(Long classId);
}
