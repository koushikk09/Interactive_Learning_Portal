/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Provides database access for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.repository;

import com.interactive_learning_portal.backend.testgeneration.entity.SmeExamPattern;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SmeExamPatternRepository extends JpaRepository<SmeExamPattern, Long> {
    Optional<SmeExamPattern> findFirstByExamCodeIgnoreCaseAndActiveTrue(String examCode);
    List<SmeExamPattern> findByExamCodeIgnoreCase(String examCode);
}
