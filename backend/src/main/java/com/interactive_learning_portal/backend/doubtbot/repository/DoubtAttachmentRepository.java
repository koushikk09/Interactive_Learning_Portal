package com.interactive_learning_portal.backend.doubtbot.repository;

import com.interactive_learning_portal.backend.doubtbot.entity.DoubtAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoubtAttachmentRepository extends JpaRepository<DoubtAttachment, Long> {

    /** Question-level attachments for one doubt */
    List<DoubtAttachment> findByDoubtIdAndResponseIsNull(Long doubtId);

    /** All attachments for a specific response */
    List<DoubtAttachment> findByResponseId(Long responseId);

    /**
     * BATCH: question-level attachments for a list of doubt IDs in one query.
     * Eliminates N+1 on list views.
     */
    @Query("""
        SELECT a FROM DoubtAttachment a
        WHERE a.doubt.id IN :doubtIds
          AND a.response IS NULL
    """)
    List<DoubtAttachment> findQuestionAttachmentsByDoubtIds(@Param("doubtIds") List<Long> doubtIds);
}