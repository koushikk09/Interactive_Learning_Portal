package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.QuizOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizOptionRepository extends JpaRepository<QuizOption, Long> {

    // Fetch all options for a question
    List<QuizOption> findByQuestion_Id(Long questionId);

    // Fetch correct option for a question
    QuizOption findByQuestion_IdAndIsCorrectTrue(Long questionId);
}


