/**
 * Author: B Tejaswini
 * Description: Spring Data repository for liveclass persistence.
 */

package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.LiveClassRecording;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
// Feature: Liveclass module component
public interface LiveClassRecordingRepository extends JpaRepository<LiveClassRecording, Long> {

// Section: Fields and dependencies
/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long liveClassId
 * Output: List<LiveClassRecording>
 */
    List<LiveClassRecording> findByLiveClass_IdOrderByCreatedAtDesc(Long liveClassId);
/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long liveClassId
 * Output: long
 */
    long countByLiveClass_Id(Long liveClassId);
}

