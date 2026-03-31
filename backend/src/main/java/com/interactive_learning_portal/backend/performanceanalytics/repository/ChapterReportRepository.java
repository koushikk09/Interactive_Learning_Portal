package com.interactive_learning_portal.backend.performanceanalytics.repository;

import com.interactive_learning_portal.backend.performanceanalytics.entity.ChapterReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChapterReportRepository extends JpaRepository<ChapterReport, Long> {

    // Used in test report — fetch all chapter rows for one attempt
    List<ChapterReport> findByAttemptId(Long attemptId);

    void deleteByAttemptId(Long attemptId);

    // Used in subject drilldown — cumulative chapter performance for one student+subject
    List<ChapterReport> findByStudentIdAndSubjectId(Long studentId, Long subjectId);

    // Used in teacher dashboard — weak chapters across all students
    // Groups by chapterId, calculates avg accuracy across students
    @Query(value =
            "SELECT chapter_id, " +
                    "SUM(correct) as totalCorrect, " +
                    "SUM(total) as totalQuestions, " +
                    "ROUND(SUM(correct) / NULLIF(SUM(total), 0), 3) as avgAccuracy " +
                    "FROM chapter_reports " +
                    "WHERE student_id IN (:studentIds) " +
                    "GROUP BY chapter_id " +
                    "ORDER BY avgAccuracy ASC",
            nativeQuery = true)
    List<Object[]> findWeakChaptersByStudentIds(List<Long> studentIds);

    // Used in subject drilldown — fetch all chapter rows for student+subject ordered by attempt
    List<ChapterReport> findByStudentIdAndSubjectIdOrderByCreatedAtAsc(Long studentId, Long subjectId);

    // Used in teacher dashboard — all chapter rows for a list of students
    List<ChapterReport> findByStudentIdIn(List<Long> studentIds);
    // Fetch chapter reports for a student scoped to specific test IDs
    List<ChapterReport> findByStudentIdAndTestIdIn(Long studentId, List<Long> testIds);
}
