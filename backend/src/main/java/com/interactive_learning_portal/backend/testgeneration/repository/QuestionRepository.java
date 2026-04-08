/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Provides database access for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.repository;
 
import java.util.List;
import java.util.Optional;
import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.interactive_learning_portal.backend.testgeneration.entity.Question;
 
@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
 
    List<Question> findBySubjectIdAndTopicId(Long subjectId, Long topicId);
 
    List<Question> findBySubjectIdAndTopicIdAndChapterId(Long subjectId, Long topicId, Integer chapterId);

    List<Question> findByCreatedBy(Long createdBy);

    List<Question> findBySubjectIdIn(Collection<Long> subjectIds);

    List<Question> findByCreatedByAndSubjectIdIn(Long createdBy, Collection<Long> subjectIds);

    List<Question> findByCreatedByAndSubjectIdAndTopicId(Long createdBy, Long subjectId, Long topicId);

    List<Question> findByCreatedByAndSubjectIdInAndTopicId(Long createdBy, Collection<Long> subjectIds, Long topicId);

    List<Question> findByCreatedByAndSubjectIdAndTopicIdAndChapterId(
            Long createdBy,
            Long subjectId,
            Long topicId,
            Integer chapterId);

    List<Question> findByCreatedByAndSubjectIdInAndTopicIdAndChapterId(
            Long createdBy,
            Collection<Long> subjectIds,
            Long topicId,
            Integer chapterId);

    org.springframework.data.domain.Page<Question> findByCreatedByAndSubjectIdAndTopicIdAndChapterId(
            Long createdBy,
            Long subjectId,
            Long topicId,
            Integer chapterId,
            org.springframework.data.domain.Pageable pageable);

    org.springframework.data.domain.Page<Question> findBySubjectIdAndTopicIdAndChapterId(
            Long subjectId,
            Long topicId,
            Integer chapterId,
            org.springframework.data.domain.Pageable pageable);

    org.springframework.data.domain.Page<Question> findByCreatedByAndSubjectIdInAndTopicIdAndChapterId(
            Long createdBy,
            Collection<Long> subjectIds,
            Long topicId,
            Integer chapterId,
            org.springframework.data.domain.Pageable pageable);

    List<Question> findBySubjectIdAndTopicIdAndDifficulty(Long subjectId, Long topicId, String difficulty);
 
    List<Question> findBySubjectIdAndTopicIdAndChapterIdAndDifficulty(
            Long subjectId,
            Long topicId,
            Integer chapterId,
            String difficulty);
 
    List<Question> findBySubjectIdAndTopicIdAndChapterIdAndQuestionTypeIn(
            Long subjectId,
            Long topicId,
            Integer chapterId,
            List<String> questionTypes);
 
    List<Question> findBySubjectIdAndTopicIdAndChapterIdAndDifficultyAndQuestionTypeIn(
            Long subjectId,
            Long topicId,
            Integer chapterId,
            String difficulty,
            List<String> questionTypes);
 
    @Query("SELECT q FROM Question q WHERE LOWER(q.questionText) IN :questionTexts")
    List<Question> findByQuestionTextsIgnoreCase(@Param("questionTexts") List<String> questionTexts);

    @Query("SELECT q FROM Question q WHERE q.createdBy = :createdBy AND LOWER(q.questionText) IN :questionTexts")
    List<Question> findByCreatedByAndQuestionTextsIgnoreCase(@Param("createdBy") Long createdBy,
                                                             @Param("questionTexts") List<String> questionTexts);

    Optional<Question> findByQuestionTextIgnoreCase(String questionText);

    Optional<Question> findByCreatedByAndQuestionTextIgnoreCase(Long createdBy, String questionText);

    Optional<Question> findByIdAndCreatedBy(Long id, Long createdBy);

    Optional<Question> findByIdAndCreatedByAndSubjectIdIn(Long id, Long createdBy, Collection<Long> subjectIds);

    List<Question> findByIdIn(List<Long> ids);

    List<Question> findByCreatedByAndIdIn(Long createdBy, List<Long> ids);

}
 
