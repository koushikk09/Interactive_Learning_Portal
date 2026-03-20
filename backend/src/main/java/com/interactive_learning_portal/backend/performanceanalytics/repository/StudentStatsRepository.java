package com.interactive_learning_portal.backend.performanceanalytics.repository;

import com.interactive_learning_portal.backend.performanceanalytics.entity.StudentStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentStatsRepository extends JpaRepository<StudentStats, Long> {

    // Used in overall dashboard — single row read for KPIs
    // Spring generates: SELECT * FROM student_stats WHERE student_id = ? AND exam_id = ?
    Optional<StudentStats> findByStudentIdAndExamId(Long studentId, Long examId);

    // Used in admin dashboard — all students for one exam
    // Spring generates: SELECT * FROM student_stats WHERE exam_id = ?
    List<StudentStats> findByExamId(Long examId);

    // Used in teacher dashboard — stats for a list of students
    List<StudentStats> findByStudentIdIn(List<Long> studentIds);

    // Used in teacher dashboard — at risk students
    // accuracy < 40% means total_correct / total_attempted_qs < 0.4
    // Derived in service layer after fetching by examId
    List<StudentStats> findByExamIdAndTestsAttemptedGreaterThan(Long examId, Integer minAttempts);
}