/**
 * Author: B Tejaswini
 * Description: Spring Data repository for liveclass persistence.
 */

package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.Poll;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Feature: Liveclass module component
public interface PollRepository extends JpaRepository<Poll, Long> {

// Section: Fields and dependencies
/**
 * Purpose: Finds by live class id order by created at desc.
 * Inputs: Long liveClassId
 * Output: List<Poll>
 */
    List<Poll> findByLiveClass_IdOrderByCreatedAtDesc(Long liveClassId);
/**
 * Purpose: Counts by live class id.
 * Inputs: Long liveClassId
 * Output: long
 */
    long countByLiveClass_Id(Long liveClassId);
}

