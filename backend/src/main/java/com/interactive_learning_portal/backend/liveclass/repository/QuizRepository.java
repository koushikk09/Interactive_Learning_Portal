package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.Quiz;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

    List<Quiz> findByCourse_IdAndIsActiveTrue(Long courseId);

    List<Quiz> findByCourse_IdOrderByCreatedAtDesc(Long courseId);

    Optional<Quiz> findFirstByCourse_IdOrderByCreatedAtDesc(Long courseId);

    Optional<Quiz> findTopByCourse_IdOrderByIdDesc(Long courseId);

    long countByCourse_Id(Long courseId);

    long countByCourse_IdAndIsActiveTrue(Long courseId);
}
