package com.interactive_learning_portal.backend.performanceanalytics.repository;

import com.interactive_learning_portal.backend.performanceanalytics.entity.SubjectReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubjectReportRepository extends JpaRepository<SubjectReport, Long> {

    // Used in test report — fetch all subject rows for one attempt
    // Spring generates: SELECT * FROM subject_reports WHERE attempt_id = ?
    List<SubjectReport> findByAttemptId(Long attemptId);

    void deleteByAttemptId(Long attemptId);

    // Used in subject drilldown — fetch all attempts for one student+subject
    // Spring generates: SELECT * FROM subject_reports WHERE student_id = ? AND subject_id IN (
    //   SELECT esm.id FROM exam_subject_mapping esm WHERE esm.subject_id = ?
    // ) ORDER BY created_at ASC
    List<SubjectReport> findByStudentIdAndExamSubjectMapping_Subject_IdOrderByCreatedAtAsc(Long studentId, Long subjectId);

    // Used in overall dashboard — fetch all subject rows for one student
    // Spring generates: SELECT * FROM subject_reports WHERE student_id = ?
    List<SubjectReport> findByStudentId(Long studentId);

    // Used in overall dashboard — fetch all subject rows for one student scoped to exam
    // Spring generates: SELECT * FROM subject_reports WHERE student_id = ? AND test_id IN (...)
    List<SubjectReport> findByStudentIdAndTestIdIn(Long studentId, List<Long> testIds);
}
