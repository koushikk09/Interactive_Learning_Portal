package com.interactive_learning_portal.backend.testgeneration.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.interactive_learning_portal.backend.testgeneration.entity.TestAttemptQuestion;

public interface TestAttemptQuestionRepository extends JpaRepository<TestAttemptQuestion, Long> {

    List<TestAttemptQuestion> findByTestAttemptId(Long attemptId);
}