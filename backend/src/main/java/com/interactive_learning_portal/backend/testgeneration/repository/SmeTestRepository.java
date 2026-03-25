/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Provides database access for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.repository;

import com.interactive_learning_portal.backend.testgeneration.entity.SmeTest;
import com.interactive_learning_portal.backend.testgeneration.enums.SmeTestStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SmeTestRepository extends JpaRepository<SmeTest, Long> {

    Optional<SmeTest> findByIdAndDeletedAtIsNull(Long id);

    List<SmeTest> findByDeletedAtIsNull();

    Page<SmeTest> findByDeletedAtIsNull(Pageable pageable);

    Page<SmeTest> findByDeletedAtIsNullAndStatus(SmeTestStatus status, Pageable pageable);

    Page<SmeTest> findByDeletedAtIsNullAndExamCodeIgnoreCase(String examCode, Pageable pageable);

    Page<SmeTest> findByDeletedAtIsNullAndStatusAndExamCodeIgnoreCase(
            SmeTestStatus status,
            String examCode,
            Pageable pageable
    );

    long countByDeletedAtIsNullAndCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
