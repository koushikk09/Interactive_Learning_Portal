/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Provides database access for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.interactive_learning_portal.backend.testgeneration.entity.Question;

@Repository
public interface TestQuestionRepository extends JpaRepository<Question, Long> {

    // Custom query to find questions by subject and topic
    List<Question> findByExamSubjectMapping_Subject_IdAndTopicId(Long subjectId, Long topicId);
}
