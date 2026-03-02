package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.LiveClassRecording;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LiveClassRecordingRepository extends JpaRepository<LiveClassRecording, Long> {
    List<LiveClassRecording> findByLiveClass_IdOrderByCreatedAtDesc(Long liveClassId);
    long countByLiveClass_Id(Long liveClassId);
}

