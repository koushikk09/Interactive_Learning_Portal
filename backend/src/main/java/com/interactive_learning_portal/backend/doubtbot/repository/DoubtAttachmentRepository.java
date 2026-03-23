/**
 * Repository interface for managing `DoubtAttachment` entities.
 *
 * Extends `JpaRepository` to provide standard CRUD operations and custom queries
 * for retrieving attachments associated with doubts and responses.
 *
 * Custom query methods:
 * 1. `findByDoubtIdAndResponseIsNull(Long doubtId)`:
 *    - Returns all attachments that belong to the main doubt question (i.e., response_id IS NULL).
 *
 * 2. `findByResponseId(Long responseId)`:
 *    - Returns all attachments associated with a specific doubt response.
 *
 * 3. `findByDoubtId(Long doubtId)`:
 *    - Returns all attachments for a doubt, including both question attachments
 *      and all associated response attachments.
 *
 * Usage:
 * - Supports retrieval of attachments for displaying in frontend doubt views
 *   and for backend processing of files.
 */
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