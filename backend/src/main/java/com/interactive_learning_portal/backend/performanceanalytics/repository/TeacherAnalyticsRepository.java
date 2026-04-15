package com.interactive_learning_portal.backend.performanceanalytics.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;

/**
 * All queries are on-demand aggregations as per the design decision for Teacher dashboards.
 *
 * Cross-module tables referenced:
 *  - live_classes        (liveclasses module)
 *  - live_class_attendance (liveclasses module)
 *  - chapter_reports     (performanceanalytics module)
 *  - subject_reports     (performanceanalytics module)
 *  - test_attempts       (testgeneration module)
 *  - test_reports        (performanceanalytics module)
 *  - doubts              (doubts module)
 *  - enrollments         (course module)
 *  - users               (auth module)
 *  - chapters            (course module)
 *  - subjects            (course module)
 */
@Repository
public interface TeacherAnalyticsRepository extends JpaRepository<LiveClass, Long> {

    // -----------------------------------------------------------------------
    // Overview KPIs
    // -----------------------------------------------------------------------

    /** Total distinct enrolled students across all courses taught by teacher */
    @Query(value = """
            SELECT COUNT(DISTINCT e.student_id)
            FROM enrollments e
            JOIN courses c ON c.id = e.course_id
            WHERE c.teacher_id = :teacherId
              AND e.status = 'ACTIVE'
            """, nativeQuery = true)
    long countDistinctStudentsByTeacher(@Param("teacherId") Long teacherId);

    /** New students enrolled in teacher's courses this calendar month */
    @Query(value = """
            SELECT COUNT(DISTINCT e.student_id)
            FROM enrollments e
            JOIN courses c ON c.id = e.course_id
            WHERE c.teacher_id = :teacherId
              AND e.status = 'ACTIVE'
              AND MONTH(e.enrolled_at) = MONTH(CURRENT_DATE)
              AND YEAR(e.enrolled_at)  = YEAR(CURRENT_DATE)
            """, nativeQuery = true)
    long countNewStudentsThisMonth(@Param("teacherId") Long teacherId);

    /** Live classes conducted this ISO week */
    @Query(value = """
            SELECT COUNT(*)
            FROM live_classes lc
            WHERE lc.teacher_id = :teacherId
              AND lc.status = 'COMPLETED'
              AND YEARWEEK(lc.scheduled_at, 1) = YEARWEEK(CURRENT_DATE, 1)
            """, nativeQuery = true)
    long countLiveClassesThisWeek(@Param("teacherId") Long teacherId);

    /** Live classes conducted last ISO week (for delta) */
    @Query(value = """
            SELECT COUNT(*)
            FROM live_classes lc
            WHERE lc.teacher_id = :teacherId
              AND lc.status = 'COMPLETED'
              AND YEARWEEK(lc.scheduled_at, 1) = YEARWEEK(CURRENT_DATE, 1) - 1
            """, nativeQuery = true)
    long countLiveClassesLastWeek(@Param("teacherId") Long teacherId);

    /** Distinct chapters covered across all live classes by teacher (ever) */
    @Query(value = """
            SELECT COUNT(DISTINCT lc.chapter_id)
            FROM live_classes lc
            WHERE lc.teacher_id = :teacherId
              AND lc.status = 'COMPLETED'
              AND lc.chapter_id IS NOT NULL
            """, nativeQuery = true)
    long countTopicsCovered(@Param("teacherId") Long teacherId);

    /** Distinct chapters covered this month */
    @Query(value = """
            SELECT COUNT(DISTINCT lc.chapter_id)
            FROM live_classes lc
            WHERE lc.teacher_id = :teacherId
              AND lc.status = 'COMPLETED'
              AND lc.chapter_id IS NOT NULL
              AND MONTH(lc.scheduled_at) = MONTH(CURRENT_DATE)
              AND YEAR(lc.scheduled_at)  = YEAR(CURRENT_DATE)
            """, nativeQuery = true)
    long countTopicsCoveredThisMonth(@Param("teacherId") Long teacherId);

    /** Total doubts resolved by teacher */
    @Query(value = """
            SELECT COUNT(*)
            FROM doubts d
            WHERE d.assigned_teacher_id = :teacherId
              AND d.status = 'RESOLVED'
            """, nativeQuery = true)
    long countDoubtsSolvedByTeacher(@Param("teacherId") Long teacherId);

    /** Doubts resolved this week */
    @Query(value = """
            SELECT COUNT(*)
            FROM doubts d
            WHERE d.assigned_teacher_id = :teacherId
              AND d.status = 'RESOLVED'
              AND YEARWEEK(d.resolved_at, 1) = YEARWEEK(CURRENT_DATE, 1)
            """, nativeQuery = true)
    long countDoubtsSolvedThisWeek(@Param("teacherId") Long teacherId);

    /** Pending (unresolved) doubts for teacher */
    @Query(value = """
            SELECT COUNT(*)
            FROM doubts d
            WHERE d.assigned_teacher_id = :teacherId
              AND d.status IN ('OPEN', 'IN_PROGRESS')
            """, nativeQuery = true)
    long countPendingDoubtsByTeacher(@Param("teacherId") Long teacherId);

    // -----------------------------------------------------------------------
    // Attendance per Live Class
    // -----------------------------------------------------------------------

    /**
     * Returns rows: [liveClassId, scheduledAt, title, attended, totalEnrolled]
     * for the last N completed live classes by this teacher.
     */
    @Query(value = """
            SELECT lc.id,
                   lc.scheduled_at,
                   lc.title,
                   COUNT(DISTINCT lca.student_id)                          AS attended,
                   (SELECT COUNT(DISTINCT e2.student_id)
                    FROM enrollments e2
                    JOIN courses c2 ON c2.id = e2.course_id
                    WHERE c2.id = lc.course_id
                      AND e2.status = 'ACTIVE')                            AS total_enrolled
            FROM live_classes lc
            LEFT JOIN live_class_attendance lca ON lca.live_class_id = lc.id
            WHERE lc.teacher_id = :teacherId
              AND lc.status = 'COMPLETED'
            GROUP BY lc.id, lc.scheduled_at, lc.title, lc.course_id
            ORDER BY lc.scheduled_at DESC
            LIMIT :last
            """, nativeQuery = true)
    List<Object[]> findAttendancePerClass(@Param("teacherId") Long teacherId,
                                          @Param("last") int last);

    // -----------------------------------------------------------------------
    // Upcoming Classes
    // -----------------------------------------------------------------------

    /**
     * Returns rows: [liveClassId, title, subjectName, scheduledAt, enrolledStudents]
     */
    @Query(value = """
            SELECT lc.id,
                   lc.title,
                   s.name                                      AS subject_name,
                   lc.scheduled_at,
                   COUNT(DISTINCT e.student_id)                AS enrolled_students
            FROM live_classes lc
            JOIN subjects s ON s.id = lc.subject_id
            JOIN courses c  ON c.id = lc.course_id
            JOIN enrollments e ON e.course_id = c.id AND e.status = 'ACTIVE'
            WHERE lc.teacher_id = :teacherId
              AND lc.status = 'SCHEDULED'
              AND lc.scheduled_at >= NOW()
            GROUP BY lc.id, lc.title, s.name, lc.scheduled_at
            ORDER BY lc.scheduled_at ASC
            LIMIT 10
            """, nativeQuery = true)
    List<Object[]> findUpcomingClasses(@Param("teacherId") Long teacherId);

    // -----------------------------------------------------------------------
    // At-Risk Students
    // -----------------------------------------------------------------------

    /**
     * Returns rows: [studentId, studentName, avgScore, testsAttempted]
     * Students with average score <= threshold across teacher's courses.
     */
    @Query(value = """
            SELECT u.id                  AS student_id,
                   u.full_name           AS student_name,
                   AVG(tr.percentage)    AS avg_score,
                   COUNT(ta.id)          AS tests_attempted
            FROM test_attempts ta
            JOIN test_reports tr ON tr.attempt_id = ta.id
            JOIN users u ON u.id = ta.student_id
            JOIN tests t ON t.id = ta.test_id
            JOIN courses c ON c.id = t.course_id
            WHERE c.teacher_id = :teacherId
              AND ta.status = 'COMPLETED'
            GROUP BY u.id, u.full_name
            HAVING AVG(tr.percentage) <= :threshold
            ORDER BY avg_score ASC
            """, nativeQuery = true)
    List<Object[]> findAtRiskStudents(@Param("teacherId") Long teacherId,
                                      @Param("threshold") int threshold);

    // -----------------------------------------------------------------------
    // Top Performers
    // -----------------------------------------------------------------------

    /**
     * Returns rows: [studentId, studentName, avgScore]
     * Top N students by average score across teacher's courses.
     */
    @Query(value = """
            SELECT u.id               AS student_id,
                   u.full_name        AS student_name,
                   AVG(tr.percentage) AS avg_score
            FROM test_attempts ta
            JOIN test_reports tr ON tr.attempt_id = ta.id
            JOIN users u ON u.id = ta.student_id
            JOIN tests t ON t.id = ta.test_id
            JOIN courses c ON c.id = t.course_id
            WHERE c.teacher_id = :teacherId
              AND ta.status = 'COMPLETED'
            GROUP BY u.id, u.full_name
            ORDER BY avg_score DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> findTopPerformers(@Param("teacherId") Long teacherId,
                                     @Param("limit") int limit);

    // -----------------------------------------------------------------------
    // Weak Topics (lowest accuracy chapters)
    // -----------------------------------------------------------------------

    /**
     * Returns rows: [chapterId, chapterName, subjectName, studentCount, avgAccuracy]
     */
    @Query(value = """
            SELECT ch.id                   AS chapter_id,
                   ch.name                 AS chapter_name,
                   s.name                  AS subject_name,
                   COUNT(DISTINCT ta.student_id) AS student_count,
                   AVG(cr.accuracy)        AS avg_accuracy
            FROM chapter_reports cr
            JOIN subject_reports sr ON sr.id = cr.subject_report_id
            JOIN test_attempts ta ON ta.id = sr.attempt_id
            JOIN tests t ON t.id = ta.test_id
            JOIN courses c ON c.id = t.course_id
            JOIN chapters ch ON ch.id = cr.chapter_id
            JOIN subjects s ON s.id = ch.subject_id
            WHERE c.teacher_id = :teacherId
              AND ta.status = 'COMPLETED'
            GROUP BY ch.id, ch.name, s.name
            ORDER BY avg_accuracy ASC
            LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> findWeakTopics(@Param("teacherId") Long teacherId,
                                  @Param("limit") int limit);

    // -----------------------------------------------------------------------
    // Strong Topics (highest accuracy chapters)
    // -----------------------------------------------------------------------

    /**
     * Returns rows: [chapterId, chapterName, subjectName, studentCount, avgAccuracy]
     */
    @Query(value = """
            SELECT ch.id                   AS chapter_id,
                   ch.name                 AS chapter_name,
                   s.name                  AS subject_name,
                   COUNT(DISTINCT ta.student_id) AS student_count,
                   AVG(cr.accuracy)        AS avg_accuracy
            FROM chapter_reports cr
            JOIN subject_reports sr ON sr.id = cr.subject_report_id
            JOIN test_attempts ta ON ta.id = sr.attempt_id
            JOIN tests t ON t.id = ta.test_id
            JOIN courses c ON c.id = t.course_id
            JOIN chapters ch ON ch.id = cr.chapter_id
            JOIN subjects s ON s.id = ch.subject_id
            WHERE c.teacher_id = :teacherId
              AND ta.status = 'COMPLETED'
            GROUP BY ch.id, ch.name, s.name
            ORDER BY avg_accuracy DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> findStrongTopics(@Param("teacherId") Long teacherId,
                                    @Param("limit") int limit);

    // -----------------------------------------------------------------------
    // Subject Performance Trend (monthly)
    // -----------------------------------------------------------------------

    /**
     * Returns rows: [month(int), year(int), avgScore, testAttempts]
     * Filtered by subjectId if provided, otherwise across all subjects.
     */
    @Query(value = """
            SELECT MONTH(ta.submitted_at)  AS month,
                   YEAR(ta.submitted_at)   AS year,
                   AVG(tr.percentage)      AS avg_score,
                   COUNT(ta.id)            AS test_attempts
            FROM test_attempts ta
            JOIN test_reports tr ON tr.attempt_id = ta.id
            JOIN tests t ON t.id = ta.test_id
            JOIN courses c ON c.id = t.course_id
            WHERE c.teacher_id = :teacherId
              AND ta.status = 'COMPLETED'
              AND (:subjectId IS NULL OR t.subject_id = :subjectId)
            GROUP BY YEAR(ta.submitted_at), MONTH(ta.submitted_at)
            ORDER BY year ASC, month ASC
            """, nativeQuery = true)
    List<Object[]> findSubjectPerformanceTrend(@Param("teacherId") Long teacherId,
                                               @Param("subjectId") Long subjectId);

    // -----------------------------------------------------------------------
    // Pending Doubts
    // -----------------------------------------------------------------------

    /**
     * Returns rows: [doubtId, studentId, studentName, questionText,
     *                subjectName, chapterName, askedAt, isUrgent]
     */
    @Query(value = """
            SELECT d.id                  AS doubt_id,
                   u.id                  AS student_id,
                   u.full_name           AS student_name,
                   d.question_text,
                   s.name               AS subject_name,
                   ch.name              AS chapter_name,
                   d.created_at         AS asked_at,
                   d.is_urgent
            FROM doubts d
            JOIN users u ON u.id = d.student_id
            LEFT JOIN subjects s ON s.id = d.subject_id
            LEFT JOIN chapters ch ON ch.id = d.chapter_id
            WHERE d.assigned_teacher_id = :teacherId
              AND d.status IN ('OPEN', 'IN_PROGRESS')
            ORDER BY d.is_urgent DESC, d.created_at ASC
            LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> findPendingDoubts(@Param("teacherId") Long teacherId,
                                     @Param("limit") int limit);
}
