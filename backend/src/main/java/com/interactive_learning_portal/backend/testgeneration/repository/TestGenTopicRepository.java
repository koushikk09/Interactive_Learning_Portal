package com.interactive_learning_portal.backend.testgeneration.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.interactive_learning_portal.backend.testgeneration.entity.Topic;

@Repository
public interface TestGenTopicRepository extends JpaRepository<Topic, Long> {

    List<Topic> findBySubjectId(Long subjectId);

    boolean existsBySubjectIdAndNameIgnoreCase(Long subjectId, String name);
}
