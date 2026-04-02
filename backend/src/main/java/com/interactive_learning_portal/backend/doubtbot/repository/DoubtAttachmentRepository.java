package com.interactive_learning_portal.backend.doubtbot.repository;

import com.interactive_learning_portal.backend.doubtbot.entity.DoubtAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoubtAttachmentRepository extends JpaRepository<DoubtAttachment, Long> {

    @Query("""
        SELECT a FROM DoubtAttachment a
        WHERE a.doubt.id = :doubtId AND a.response IS NULL
    """)
    List<DoubtAttachment> findByDoubtIdAndResponseIsNull(@Param("doubtId") Long doubtId);

    @Query("""
        SELECT a FROM DoubtAttachment a
        WHERE a.response.id = :responseId
    """)
    List<DoubtAttachment> findByResponseId(@Param("responseId") Long responseId);

    @Query("""
        SELECT a FROM DoubtAttachment a
        WHERE a.doubt.id IN :doubtIds AND a.response IS NULL
    """)
    List<DoubtAttachment> findQuestionAttachmentsByDoubtIds(@Param("doubtIds") List<Long> doubtIds);
}