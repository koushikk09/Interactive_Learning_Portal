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
import java.util.Optional;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    // ── Admin filtered queries ────────────────────────────────────────────────

    @Query("""
           SELECT f FROM Feedback f
           WHERE (:type     IS NULL OR f.feedbackType   = :type)
             AND (:source   IS NULL OR f.feedbackSource = :source)
             AND (:status   IS NULL OR f.status         = :status)
             AND (:severity IS NULL OR f.severity       = :severity)
           ORDER BY f.createdAt DESC
           """)
    List<Feedback> findByFilters(
            @Param("type")     FeedbackType     type,
            @Param("source")   FeedbackSource   source,
            @Param("status")   FeedbackStatus   status,
            @Param("severity") FeedbackSeverity severity
    );

    // ── Reference-based queries (admin analytics) ─────────────────────────────

    @Query("SELECT f FROM Feedback f WHERE f.feedbackType = 'TEST'   AND f.referenceId = :testId   ORDER BY f.createdAt DESC")
    List<Feedback> findByTestId(@Param("testId") Long testId);

    @Query("SELECT f FROM Feedback f WHERE f.feedbackType = 'COURSE' AND f.referenceId = :courseId ORDER BY f.createdAt DESC")
    List<Feedback> findByCourseId(@Param("courseId") Long courseId);

    // ── Student / parent history ───────────────────────────────────────────────

    List<Feedback> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    List<Feedback> findByParentIdOrderByCreatedAtDesc(Long parentId);

    // ── Duplicate guard ────────────────────────────────────────────────────────

    boolean existsByStudentIdAndFeedbackTypeAndReferenceId(
            Long studentId, FeedbackType feedbackType, Long referenceId);

    // ══════════════════════════════════════════════════════════════════════════
    // OPTIMIZED scalar queries — fetch ONLY the id/title needed, no entity load
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Fetch students.id from the students table using users.id.
     * Returns a plain Long — no User join, no roles fetch.
     * Replaces studentRepo.findByUserId() which JOIN FETCHes the full User.
     */
    @Query(value = "SELECT id FROM students WHERE user_id = :userId LIMIT 1", nativeQuery = true)
    Optional<Long> findStudentIdByUserId(@Param("userId") Long userId);

    /**
     * Fetch parents.id from the parents table using users.id.
     * Returns a plain Long — no User join, no roles fetch.
     * Replaces parentRepo.findByUserId() which JOIN FETCHes the full User.
     */
    @Query(value = "SELECT id FROM parents WHERE user_id = :userId LIMIT 1", nativeQuery = true)
    Optional<Long> findParentIdByUserId(@Param("userId") Long userId);

    /**
     * Fetch only the test title — avoids loading the full Test entity.
     */
    @Query(value = "SELECT title FROM tests WHERE id = :testId LIMIT 1", nativeQuery = true)
    Optional<String> findTestTitleById(@Param("testId") Long testId);

    /**
     * Fetch only the course title — avoids the massive Course entity join
     * (exam, subject, courseType, createdBy user, teacher, user_roles etc.).
     */
    @Query(value = "SELECT title FROM courses WHERE id = :courseId LIMIT 1", nativeQuery = true)
    Optional<String> findCourseTitleById(@Param("courseId") Long courseId);

    /**
     * Check active purchase existence for the parent-feedback enrollment guard.
     * Single query — replaces the two separate purchaseRepo calls (direct + bundle).
     */
    @Query(value = """
            SELECT COUNT(*) FROM student_purchases
            WHERE student_id = :studentId
              AND is_active   = true
              AND (expiry_date IS NULL OR expiry_date > NOW())
            LIMIT 1
            """, nativeQuery = true)
    int countActivePurchases(@Param("studentId") Long studentId);
}