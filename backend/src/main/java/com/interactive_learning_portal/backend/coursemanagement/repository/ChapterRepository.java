package com.interactive_learning_portal.backend.coursemanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.interactive_learning_portal.backend.coursemanagement.entity.Chapter;

@Repository
public interface ChapterRepository extends JpaRepository<Chapter, Long> {

    List<Chapter> findByTopic_Id(Long topicId);

    boolean existsByTopic_IdAndTitleIgnoreCase(Long topicId, String title);
}
