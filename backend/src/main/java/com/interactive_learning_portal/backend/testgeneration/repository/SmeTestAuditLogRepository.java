/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Provides database access for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.repository;

import com.interactive_learning_portal.backend.testgeneration.entity.SmeTestAuditLog;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SmeTestAuditLogRepository extends JpaRepository<SmeTestAuditLog, Long> {
    Page<SmeTestAuditLog> findByTestIdOrderByCreatedAtDesc(Long testId, Pageable pageable);
    List<SmeTestAuditLog> findByTestIdOrderByCreatedAtDesc(Long testId);
}
