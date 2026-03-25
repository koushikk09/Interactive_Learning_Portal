// author name : Emireddy Roshini
// This repository manages database operations for feedback attachments
// It allows fetching all attachments for a specific feedback
// It also supports deleting attachments linked to a feedback
package com.interactive_learning_portal.backend.feedback.repository;

import com.interactive_learning_portal.backend.feedback.entity.FeedbackAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackAttachmentRepository extends JpaRepository<FeedbackAttachment, Long> {

    List<FeedbackAttachment> findByFeedbackId(Long feedbackId);

    void deleteByFeedbackId(Long feedbackId);
}