package com.interactive_learning_portal.backend.coursemanagement.repository;

import com.interactive_learning_portal.backend.coursemanagement.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TopicRepository extends JpaRepository<Topic, Long> {

    List<Topic> findByChapterId(Long chapterId);
}