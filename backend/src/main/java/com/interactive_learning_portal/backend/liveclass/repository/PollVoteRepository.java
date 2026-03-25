/**
 * Author: B Tejaswini
 * Description: Spring Data repository for liveclass persistence.
 */

package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.PollVote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// Feature: Liveclass module component
public interface PollVoteRepository extends JpaRepository<PollVote, Long> {

// Section: Fields and dependencies
/**
 * Purpose: Finds by poll id and student id.
 * Inputs: Long pollId, Long studentId
 * Output: Optional<PollVote>
 */
    Optional<PollVote> findByPoll_IdAndStudent_Id(Long pollId, Long studentId);

/**
 * Purpose: Finds by poll id.
 * Inputs: Long pollId
 * Output: List<PollVote>
 */
    List<PollVote> findByPoll_Id(Long pollId);
}

