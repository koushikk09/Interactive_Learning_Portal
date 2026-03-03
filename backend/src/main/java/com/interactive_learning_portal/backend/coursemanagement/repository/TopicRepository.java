package com.interactive_learning_portal.backend.coursemanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.interactive_learning_portal.backend.coursemanagement.entity.Topic;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Long> {

    List<Topic> findBySubject_Id(Long subjectId);

    boolean existsBySubject_IdAndTitleIgnoreCase(Long subjectId, String title);
}
