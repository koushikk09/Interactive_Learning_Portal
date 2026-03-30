/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Provides database access for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.interactive_learning_portal.backend.testgeneration.entity.TestAttempt;

public interface TestAttemptRepository extends JpaRepository<TestAttempt, Long> {

    long countByTestIdAndStudentId(Long testId, Long studentId);

    @Query("""
            select distinct ta
            from TestAttempt ta
            left join fetch ta.testAttemptQuestions taq
            left join fetch taq.question q
            left join fetch q.options
            """)
    List<TestAttempt> findAllWithQuestions();

    @Query("""
            select distinct ta
            from TestAttempt ta
            left join fetch ta.testAttemptQuestions taq
            left join fetch taq.question q
            left join fetch q.options
            where ta.id = :id
            """)
    Optional<TestAttempt> findByIdWithQuestions(@Param("id") Long id);
}
