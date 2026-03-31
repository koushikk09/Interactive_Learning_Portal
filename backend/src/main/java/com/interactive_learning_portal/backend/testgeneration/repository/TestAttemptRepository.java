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
            """)
    List<TestAttempt> findAllWithQuestions();

    @Query("""
            select distinct ta
            from TestAttempt ta
            left join fetch ta.testAttemptQuestions taq
            left join fetch taq.question q
            where ta.id = :id
            """)
    Optional<TestAttempt> findByIdWithQuestions(@Param("id") Long id);

    @Query("""
            select distinct ta
            from TestAttempt ta
            join Test t on t.id = ta.testId
            left join fetch ta.testAttemptQuestions taq
            left join fetch taq.question q
            where ta.studentId = :studentId
            order by ta.id desc
            """)
    List<TestAttempt> findAllByStudentIdWithQuestions(@Param("studentId") Long studentId);

    @Query("""
            select distinct ta
            from TestAttempt ta
            join Test t on t.id = ta.testId
            left join fetch ta.testAttemptQuestions taq
            left join fetch taq.question q
            where ta.studentId = :studentId
              and t.testTypeId = :testTypeId
            order by ta.id desc
            """)
    List<TestAttempt> findAllByStudentIdAndTestTypeIdWithQuestions(
            @Param("studentId") Long studentId,
            @Param("testTypeId") Long testTypeId);
}
