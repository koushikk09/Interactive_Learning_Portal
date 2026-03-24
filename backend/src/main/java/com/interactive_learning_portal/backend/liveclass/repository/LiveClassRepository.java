/**
 * Author: B Tejaswini
 * Description: Spring Data repository for liveclass persistence.
 */

package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
// Feature: Liveclass module component
public interface LiveClassRepository extends JpaRepository<LiveClass, Long> {

// Section: Fields and dependencies

/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: LiveClassStatus status
 * Output: List<LiveClass>
 */
    List<LiveClass> findByStatus(LiveClassStatus status);

/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: LiveClassStatus status, Pageable pageable
 * Output: Page<LiveClass>
 */
    Page<LiveClass> findByStatus(LiveClassStatus status, Pageable pageable);

/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long courseId
 * Output: List<LiveClass>
 */
    List<LiveClass> findByCourse_Id(Long courseId);

/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long courseId, LiveClassStatus status
 * Output: Optional<LiveClass>
 */
    Optional<LiveClass> findTopByCourse_IdAndStatusOrderByScheduledTimeDesc(Long courseId, LiveClassStatus status);
}
