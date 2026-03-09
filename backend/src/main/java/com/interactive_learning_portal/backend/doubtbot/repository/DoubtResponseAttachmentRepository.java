package com.interactive_learning_portal.backend.doubtbot.repository;

import com.interactive_learning_portal.backend.doubtbot.entity.DoubtResponseAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoubtResponseAttachmentRepository extends JpaRepository<DoubtResponseAttachment, Long> {
    List<DoubtResponseAttachment> findByResponseId(Long responseId);
}