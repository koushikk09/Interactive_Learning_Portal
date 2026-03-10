package com.interactive_learning_portal.backend.doubtbot.repository;

import com.interactive_learning_portal.backend.doubtbot.entity.DoubtAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoubtAttachmentRepository extends JpaRepository<DoubtAttachment, Long> {

    /** All attachments for a doubt question (response_id IS NULL) */
    List<DoubtAttachment> findByDoubtIdAndResponseIsNull(Long doubtId);

    /** All attachments for a specific response (response_id = ?) */
    List<DoubtAttachment> findByResponseId(Long responseId);

    /** All attachments for a doubt — both question and all responses */
    List<DoubtAttachment> findByDoubtId(Long doubtId);
}