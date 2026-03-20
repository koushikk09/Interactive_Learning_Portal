package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    // Check if student already attempted quiz
    boolean existsByQuiz_IdAndStudent_Id(Long quizId, Long studentId);

    // Fetch attempt by quiz & student
    Optional<QuizAttempt> findByQuiz_IdAndStudent_Id(Long quizId, Long studentId);

    List<QuizAttempt> findByQuiz_Id(Long quizId);
}


