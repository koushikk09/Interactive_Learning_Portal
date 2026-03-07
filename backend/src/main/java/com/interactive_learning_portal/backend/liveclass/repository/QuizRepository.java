package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.Quiz;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

    List<Quiz> findByLiveClass_IdAndIsActiveTrue(Long classId);

    List<Quiz> findByLiveClass_IdOrderByCreatedAtDesc(Long classId);

    Optional<Quiz> findFirstByLiveClass_IdOrderByCreatedAtDesc(Long classId);

    Optional<Quiz> findTopByLiveClass_IdOrderByIdDesc(Long classId);

    long countByLiveClass_Id(Long classId);

    long countByLiveClass_IdAndIsActiveTrue(Long classId);
}
