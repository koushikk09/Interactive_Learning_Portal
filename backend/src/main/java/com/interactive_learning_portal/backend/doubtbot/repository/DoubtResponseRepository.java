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
          AND r.responderRole = com.interactive_learning_portal.backend.doubtbot.entity.DoubtResponse$ResponderRole.TEACHER
          AND r.isRead = false
    """)
    int markTeacherResponsesAsRead(@Param("doubtId") Long doubtId);
}