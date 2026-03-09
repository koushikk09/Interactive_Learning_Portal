package com.interactive_learning_portal.backend.doubtmodule.repository;

import com.interactive_learning_portal.backend.doubtmodule.entity.DoubtAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DoubtAttachmentRepository extends JpaRepository<DoubtAttachment, Long> {
}