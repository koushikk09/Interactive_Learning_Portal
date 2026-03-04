package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {

    // Fetch all questions of a quiz
    List<QuizQuestion> findByQuiz_Id(Long quizId);
}


