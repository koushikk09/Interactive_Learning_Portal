package com.interactive_learning_portal.backend.testgeneration.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.interactive_learning_portal.backend.testgeneration.entity.Chapter;

@Repository
public interface TestGenChapterRepository extends JpaRepository<Chapter, Long> {

    List<Chapter> findBySubjectIdAndTopicId(Long subjectId, Long topicId);

    boolean existsBySubjectIdAndTopicIdAndNameIgnoreCase(Long subjectId, Long topicId, String name);
}
