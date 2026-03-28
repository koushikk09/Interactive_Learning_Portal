/** Author name: Emireddy Roshini */
package com.interactive_learning_portal.backend.doubtbot.repository;

import com.interactive_learning_portal.backend.doubtbot.entity.DoubtAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    /**
     * OPTIMIZED: batch fetch question-level attachments for a list of doubt IDs in one query.
     * Replaces the per-row findByDoubtIdAndResponseIsNull() loop in list views.
     * Uses idx_da_doubt_response composite index (doubt_id, response_id).
     * Called by toDTOList() to eliminate attachment N+1 on doubt list pages.
     */
    @Query("""
        SELECT a FROM DoubtAttachment a
        WHERE a.doubt.id IN :doubtIds
          AND a.response IS NULL
    """)
    List<DoubtAttachment> findQuestionAttachmentsByDoubtIds(@Param("doubtIds") List<Long> doubtIds);
}