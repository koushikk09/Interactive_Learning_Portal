package com.interactive_learning_portal.backend.performanceanalytics.repository;

import com.interactive_learning_portal.backend.performanceanalytics.entity.TestReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TestReportRepository extends JpaRepository<TestReport, Long> {

    // Used when student clicks "View Report" — fetches one report by attempt
    // Spring generates: SELECT * FROM test_reports WHERE attempt_id = ?
    Optional<TestReport> findByAttemptId(Long attemptId);

    void deleteByAttemptId(Long attemptId);

    // Used by rank computation job — fetches all students who attempted a test
    // Spring generates: SELECT * FROM test_reports WHERE test_id = ?
    List<TestReport> findByTestId(Long testId);

    // Used for student overall dashboard — score trend chart
    // Spring generates: SELECT * FROM test_reports WHERE student_id = ? ORDER BY created_at DESC
    List<TestReport> findByStudentIdOrderByCreatedAtDesc(Long studentId);
}
