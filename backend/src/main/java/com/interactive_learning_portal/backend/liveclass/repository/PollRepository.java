package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.Poll;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PollRepository extends JpaRepository<Poll, Long> {
    List<Poll> findByLiveClass_IdOrderByCreatedAtDesc(Long liveClassId);
    long countByLiveClass_Id(Long liveClassId);
}

