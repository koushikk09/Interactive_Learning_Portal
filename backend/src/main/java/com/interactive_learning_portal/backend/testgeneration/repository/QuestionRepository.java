package com.interactive_learning_portal.backend.testgeneration.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.interactive_learning_portal.backend.testgeneration.entity.Question;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findBySubjectIdAndTopicId(Long subjectId, Long topicId);

    List<Question> findBySubjectIdAndTopicIdAndChapterId(Long subjectId, Long topicId, Integer chapterId);

    List<Question> findBySubjectIdAndTopicIdAndDifficulty(Long subjectId, Long topicId, String difficulty);

    List<Question> findBySubjectIdAndTopicIdAndChapterIdAndDifficulty(
            Long subjectId,
            Long topicId,
            Integer chapterId,
            String difficulty);
}
