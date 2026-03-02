package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    // Check if student already attempted quiz
    boolean existsByQuizIdAndStudentId(Long quizId, Long studentId);

    // Fetch attempt by quiz & student
    Optional<QuizAttempt> findByQuizIdAndStudentId(Long quizId, Long studentId);
}


