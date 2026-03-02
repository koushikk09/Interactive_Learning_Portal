package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

    List<Quiz> findByClassIdAndIsActiveTrue(Long classId);

    List<Quiz> findByClassIdOrderByCreatedAtDesc(Long classId);

    Optional<Quiz> findFirstByClassIdOrderByCreatedAtDesc(Long classId);

    Optional<Quiz> findTopByClassIdOrderByQuizIdDesc(Long classId);

    long countByClassId(Long classId);

    long countByClassIdAndIsActiveTrue(Long classId);
}


