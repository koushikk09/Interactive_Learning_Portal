package com.interactive_learning_portal.backend.feedback.repository;

import com.interactive_learning_portal.backend.feedback.entity.Feedback;
import com.interactive_learning_portal.backend.feedback.enums.FeedbackAdminStatus;
import com.interactive_learning_portal.backend.feedback.enums.FeedbackSeverity;
import com.interactive_learning_portal.backend.feedback.enums.FeedbackType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    // ── User-side queries ──────────────────────────────────────────────────────

    List<Feedback> findBySubmittedByUserId(Long userId);

    Page<Feedback> findBySubmittedByUserId(Long userId, Pageable pageable);

    List<Feedback> findBySubmittedByUserIdAndFeedbackType(Long userId, FeedbackType type);

    Optional<Feedback> findBySubmittedByUserIdAndCourseId(Long userId, Long courseId);

    Optional<Feedback> findBySubmittedByUserIdAndTestAttemptId(Long userId, Long testAttemptId);

    // ── Admin filter queries ───────────────────────────────────────────────────

    Page<Feedback> findByFeedbackType(FeedbackType type, Pageable pageable);

    Page<Feedback> findByAdminStatus(FeedbackAdminStatus status, Pageable pageable);

    Page<Feedback> findBySeverity(FeedbackSeverity severity, Pageable pageable);

    Page<Feedback> findByFeedbackTypeAndAdminStatus(FeedbackType type, FeedbackAdminStatus status, Pageable pageable);

    @Query("""
        SELECT f FROM Feedback f
        WHERE (:type     IS NULL OR f.feedbackType = :type)
          AND (:status   IS NULL OR f.adminStatus  = :status)
          AND (:severity IS NULL OR f.severity     = :severity)
          AND (:userId   IS NULL OR f.submittedByUserId = :userId)
        """)
    Page<Feedback> findWithFilters(
            @Param("type")     FeedbackType type,
            @Param("status")   FeedbackAdminStatus status,
            @Param("severity") FeedbackSeverity severity,
            @Param("userId")   Long userId,
            Pageable pageable
    );

    // ── Analytics / counts ─────────────────────────────────────────────────────

    long countByFeedbackType(FeedbackType type);

    long countByAdminStatus(FeedbackAdminStatus status);

    @Query("SELECT f.feedbackType, COUNT(f) FROM Feedback f GROUP BY f.feedbackType")
    List<Object[]> countByEachType();

    @Query("SELECT f.adminStatus, COUNT(f) FROM Feedback f GROUP BY f.adminStatus")
    List<Object[]> countByEachStatus();

    // ── Unread count for a user ────────────────────────────────────────────────

    long countBySubmittedByUserIdAndIsReadByUser(Long userId, Boolean isRead);
}