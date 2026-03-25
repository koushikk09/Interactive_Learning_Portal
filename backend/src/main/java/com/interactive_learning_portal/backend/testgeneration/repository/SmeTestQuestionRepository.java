/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Provides database access for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.repository;

import com.interactive_learning_portal.backend.testgeneration.entity.SmeTestQuestion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SmeTestQuestionRepository extends JpaRepository<SmeTestQuestion, Long> {
    List<SmeTestQuestion> findByTestId(Long testId);
}
