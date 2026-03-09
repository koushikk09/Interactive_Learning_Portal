package com.interactive_learning_portal.backend.doubtmodule.repository;

import com.interactive_learning_portal.backend.doubtmodule.entity.DoubtResponse;
import com.interactive_learning_portal.backend.doubtmodule.entity.ResponderRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoubtResponseRepository extends JpaRepository<DoubtResponse, Long> {

    List<DoubtResponse> findByDoubtIdOrderByCreatedAtAsc(Long doubtId);

    /**
     * Mark all teacher responses on a doubt as read.
     * Called when student opens the doubt detail page.
     */
    @Modifying
    @Query("""
           UPDATE DoubtResponse r
           SET r.isRead = true
           WHERE r.doubt.id = :doubtId
             AND r.responderRole = :role
             AND r.isRead = false
           """)
    void markAllAsRead(@Param("doubtId") Long doubtId, @Param("role") ResponderRole role);
}