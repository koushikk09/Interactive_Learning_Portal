//Author name : Emireddy Roshini
// This repository handles all database operations related to Feedback
// It provides methods to fetch feedback with filters, by test/course, and by user (student/parent)
// It also prevents duplicate feedback submissions using existence checks
package com.interactive_learning_portal.backend.feedback.repository;

import com.interactive_learning_portal.backend.feedback.entity.Feedback;
import com.interactive_learning_portal.backend.feedback.enums.FeedbackSource;
import com.interactive_learning_portal.backend.feedback.enums.FeedbackStatus;
import com.interactive_learning_portal.backend.feedback.enums.FeedbackType;
import com.interactive_learning_portal.backend.feedback.enums.FeedbackSeverity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    // ── Admin filtered queries ────────────────────────────────────────────────

    /**
     * Main admin list endpoint with all optional filters.
     * Any null parameter is treated as "no filter for that field".
     */
    @Query("""
           SELECT f FROM Feedback f
           WHERE (:type   IS NULL OR f.feedbackType   = :type)
             AND (:source IS NULL OR f.feedbackSource = :source)
             AND (:status IS NULL OR f.status         = :status)
             AND (:severity IS NULL OR f.severity     = :severity)
           ORDER BY f.createdAt DESC
           """)
    List<Feedback> findByFilters(
            @Param("type")     FeedbackType   type,
            @Param("source")   FeedbackSource source,
            @Param("status")   FeedbackStatus status,
            @Param("severity") FeedbackSeverity severity
    );

    // ── Reference-based queries (admin analytics) ─────────────────────────────

    /** All feedback for a specific test (referenceId = testId, type = TEST) */
    @Query("""
           SELECT f FROM Feedback f
           WHERE f.feedbackType = 'TEST'
             AND f.referenceId  = :testId
           ORDER BY f.createdAt DESC
           """)
    List<Feedback> findByTestId(@Param("testId") Long testId);

    /** All feedback for a specific course (referenceId = courseId, type = COURSE) */
    @Query("""
           SELECT f FROM Feedback f
           WHERE f.feedbackType = 'COURSE'
             AND f.referenceId  = :courseId
           ORDER BY f.createdAt DESC
           """)
    List<Feedback> findByCourseId(@Param("courseId") Long courseId);

    // ── Student / parent history ───────────────────────────────────────────────

    /** All feedback submitted by a student (across types) */
    List<Feedback> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    /** All feedback submitted by a parent */
    List<Feedback> findByParentIdOrderByCreatedAtDesc(Long parentId);

    // ── Duplicate guards ───────────────────────────────────────────────────────

    /**
     * Checks if a student has already submitted test feedback for this attempt's test.
     * Prevents double-submission after re-testing.
     */
    boolean existsByStudentIdAndFeedbackTypeAndReferenceId(
            Long studentId,
            FeedbackType feedbackType,
            Long referenceId
    );
}