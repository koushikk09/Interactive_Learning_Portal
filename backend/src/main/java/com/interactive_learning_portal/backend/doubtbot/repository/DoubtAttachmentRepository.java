package com.interactive_learning_portal.backend.doubtbot.repository;

import com.interactive_learning_portal.backend.doubtbot.entity.DoubtAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoubtAttachmentRepository extends JpaRepository<DoubtAttachment, Long> {

    List<DoubtAttachment> findByDoubtId(Long doubtId);
}