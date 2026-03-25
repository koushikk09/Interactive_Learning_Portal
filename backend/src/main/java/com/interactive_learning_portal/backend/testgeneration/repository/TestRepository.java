/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Provides database access for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.interactive_learning_portal.backend.testgeneration.entity.Test;

public interface TestRepository extends JpaRepository<Test, Long> {
    Optional<Test> findByTitleIgnoreCase(String title);

    List<Test> findByCreatedBy(Long createdBy);

    Optional<Test> findByIdAndCreatedBy(Long id, Long createdBy);
}
