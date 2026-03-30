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

import com.interactive_learning_portal.backend.testgeneration.entity.Test;

public interface TestRepository extends JpaRepository<Test, Long> {
    Optional<Test> findByTitleIgnoreCase(String title);

    List<Test> findByCreatedBy(Long createdBy);

    Optional<Test> findByIdAndCreatedBy(Long id, Long createdBy);

    @Query("""
            select distinct t
            from Test t
            left join fetch t.testQuestions tq
            left join fetch tq.question q
            left join fetch q.options
            """)
    List<Test> findAllWithQuestions();

    @Query("""
            select distinct t
            from Test t
            left join fetch t.testQuestions tq
            left join fetch tq.question q
            left join fetch q.options
            where t.id = :id
            """)
    Optional<Test> findByIdWithQuestions(@Param("id") Long id);

    @Query("""
            select distinct t
            from Test t
            left join fetch t.testQuestions tq
            left join fetch tq.question q
            left join fetch q.options
            where t.id = :id and t.createdBy = :createdBy
            """)
    Optional<Test> findByIdAndCreatedByWithQuestions(@Param("id") Long id,
                                                     @Param("createdBy") Long createdBy);

    @Query("""
            select distinct t
            from Test t
            left join fetch t.testQuestions tq
            left join fetch tq.question q
            left join fetch q.options
            where t.createdBy = :createdBy
            """)
    List<Test> findByCreatedByWithQuestions(@Param("createdBy") Long createdBy);
}
