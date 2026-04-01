package com.interactive_learning_portal.backend.feedback.repository;

import com.interactive_learning_portal.backend.feedback.dto.FeedbackResponse.ReferenceNameDto;
import com.interactive_learning_portal.backend.feedback.entity.Feedback;
import com.interactive_learning_portal.backend.feedback.enums.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    // Admin filtered list with all filters
    @Query("""
           SELECT f FROM Feedback f
           WHERE (:type     IS NULL OR f.feedbackType   = :type)
             AND (:category IS NULL OR f.category       = :category)
             AND (:status   IS NULL OR f.status         = :status)
             AND (:severity IS NULL OR f.severity       = :severity)
           ORDER BY f.createdAt DESC
           """)
    List<Feedback> findByFilters(
            @Param("type")     FeedbackType     type,
            @Param("category") FeedbackCategory category,
            @Param("status")   FeedbackStatus   status,
            @Param("severity") FeedbackSeverity severity
    );

    // Filter by specific course reference
    @Query("""
           SELECT f FROM Feedback f
           WHERE f.feedbackType = :type
             AND f.referenceId = :referenceId
             AND (:category IS NULL OR f.category = :category)
           ORDER BY f.createdAt DESC
           """)
    List<Feedback> findByReferenceAndType(
            @Param("referenceId") Long referenceId,
            @Param("type") FeedbackType type,
            @Param("category") FeedbackCategory category
    );

    // Filter by specific test reference
    @Query("""
           SELECT f FROM Feedback f
           WHERE f.feedbackType = :type
             AND f.referenceId = :referenceId
           ORDER BY f.createdAt DESC
           """)
    List<Feedback> findByTestReference(
            @Param("referenceId") Long referenceId,
            @Param("type") FeedbackType type
    );

    // Distinct courses with feedback
    @Query("""
           SELECT DISTINCT NEW com.interactive_learning_portal.backend.feedback.dto.FeedbackResponse$ReferenceNameDto(
               f.referenceId, f.referenceName)
           FROM Feedback f
           WHERE f.feedbackType = :type
             AND f.referenceId IS NOT NULL
           ORDER BY f.referenceName ASC
           """)
    List<ReferenceNameDto> findDistinctCourseReferences(@Param("type") FeedbackType type);

    // Distinct tests with feedback
    @Query("""
           SELECT DISTINCT NEW com.interactive_learning_portal.backend.feedback.dto.FeedbackResponse$ReferenceNameDto(
               f.referenceId, f.referenceName)
           FROM Feedback f
           WHERE f.feedbackType = :type
             AND f.referenceId IS NOT NULL
           ORDER BY f.referenceName ASC
           """)
    List<ReferenceNameDto> findDistinctTestReferences(@Param("type") FeedbackType type);

    // Student history
    List<Feedback> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    // Parent history
    List<Feedback> findByParentIdOrderByCreatedAtDesc(Long parentId);

    // Duplicate guards
    boolean existsByStudentIdAndFeedbackTypeAndReferenceId(
            Long studentId, FeedbackType feedbackType, Long referenceId);

    // Helper queries
    @Query(value = "SELECT id FROM students WHERE user_id = :userId LIMIT 1", nativeQuery = true)
    Optional<Long> findStudentIdByUserId(@Param("userId") Long userId);

    @Query(value = "SELECT id FROM parents WHERE user_id = :userId LIMIT 1", nativeQuery = true)
    Optional<Long> findParentIdByUserId(@Param("userId") Long userId);

    @Query(value = "SELECT title FROM tests WHERE id = :testId LIMIT 1", nativeQuery = true)
    Optional<String> findTestTitleById(@Param("testId") Long testId);

    @Query(value = "SELECT title FROM courses WHERE id = :courseId LIMIT 1", nativeQuery = true)
    Optional<String> findCourseTitleById(@Param("courseId") Long courseId);
}