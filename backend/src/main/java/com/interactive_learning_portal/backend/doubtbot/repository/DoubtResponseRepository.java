/**
 * Repository interface for managing `DoubtResponse` entities.
 *
 * Extends `JpaRepository` to provide standard CRUD operations and
 * custom queries for fetching responses, counting them, and
 * updating read status.
 *
 * Key query methods:
 *
 * 1. `findByDoubtIdWithAttachments(Long doubtId)`:
 *    - Fetches all responses for a specific doubt along with their attachments
 *      using LEFT JOIN FETCH to avoid the N+1 select problem.
 *    - Results are ordered by creation time ascending.
 *
 * 2. `countByDoubtId(Long doubtId)`:
 *    - Returns the total number of responses associated with a specific doubt.
 *
 * 3. `markTeacherResponsesAsRead(Long doubtId)`:
 *    - Marks all unread teacher responses for a given doubt as read.
 *    - This is called when a student opens the doubt to view responses.
 *    - Uses a `@Modifying` query to perform bulk update efficiently.
 *
 * Usage:
 * - Supports fetching full-detail doubt views, counting responses,
 *   and updating read-status for notifications.
 */
package com.interactive_learning_portal.backend.doubtbot.repository;

import com.interactive_learning_portal.backend.doubtbot.entity.DoubtResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoubtResponseRepository extends JpaRepository<DoubtResponse, Long> {

    // Fetch all responses for a doubt with attachments eagerly (avoids N+1)
    @Query("""
        SELECT r FROM DoubtResponse r
        LEFT JOIN FETCH r.attachments
        WHERE r.doubt.id = :doubtId
        ORDER BY r.createdAt ASC
    """)
    List<DoubtResponse> findByDoubtIdWithAttachments(@Param("doubtId") Long doubtId);

    long countByDoubtId(Long doubtId);

    /**
     * Called when student opens a doubt — marks all teacher responses as read.
     */
    @Modifying
    @Query("""
        UPDATE DoubtResponse r
        SET r.isRead = true
        WHERE r.doubt.id = :doubtId
          AND r.responderRole = com.interactive_learning_portal.backend.doubtbot.entity.DoubtResponse.ResponderRole.TEACHER
          AND r.isRead = false
    """)
    int markTeacherResponsesAsRead(@Param("doubtId") Long doubtId);
}