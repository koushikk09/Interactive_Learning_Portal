package com.interactive_learning_portal.backend.performanceanalytics.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.util.List;

@Repository
public class AnalyticsQueryRepository {

    private static final int EXAM_TEST_TYPE_ID = 3;

    @Autowired
    private EntityManager entityManager;

    @SuppressWarnings("unchecked")
    private List<Object[]> getObjectArrayResultList(Query query) {
        return (List<Object[]>) query.getResultList();
    }

    @SuppressWarnings("unchecked")
    private List<Object> getObjectResultList(Query query) {
        return (List<Object>) query.getResultList();
    }

    // ─────────────────────────────────────────────────────────────
    // DASHBOARD 1 — TEST REPORT
    // ─────────────────────────────────────────────────────────────

    // Fetch test metadata: attempt + test + exam + course
    // Column order: id, test_id, title, exam_id, examName, course_id, courseName,
    //               start_time, end_time, time_taken_seconds, duration_minutes,
    //               score, max_score, percentage, questions_attempted,
    //               questions_correct, questions_incorrect, questions_skipped,
    //               total_questions, student_id, status
    public Object[] getTestMetadata(Long attemptId) {
        String sql = "SELECT ta.id, ta.test_id, t.title, t.exam_id, e.name, t.course_id, c.title, " +
                "ta.start_time, ta.end_time, ta.time_taken_seconds, t.duration_minutes, " +
                "ta.score, ta.max_score, ta.percentage, ta.questions_attempted, " +
                "ta.questions_correct, ta.questions_incorrect, ta.questions_skipped, " +
                "ta.total_questions, ta.student_id, ta.status " +
                "FROM TEST_ATTEMPTS ta " +
                "JOIN TESTS t ON ta.test_id = t.id " +
                "JOIN EXAMS e ON t.exam_id = e.id " +
                "JOIN COURSES c ON t.course_id = c.id " +
                "WHERE ta.id = :attemptId";

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("attemptId", attemptId);
        List<Object[]> results = getObjectArrayResultList(query);
        return results.isEmpty() ? null : results.get(0);
    }

    // Fetch all answers with question metadata for one attempt
    // Column order: answerId, questionId, subjectId, chapterId, topicId,
    //               difficulty, questionType, isCorrect, marksObtained,
    //               maxMarks, timeSpentSeconds, selectedOptionId
    public List<Object[]> getAnswersWithQuestions(Long attemptId, Long subjectId) {
        String sql = "SELECT ta.id, ta.question_id, esm.subject_id, q.chapter_id, q.topic_id, " +
                "q.difficulty, q.question_type, ta.is_correct, ta.marks_obtained, " +
                "ta.max_marks, COALESCE(ta.time_spent_seconds, 0), ta.selected_option_id " +
                "FROM TEST_ANSWERS ta " +
                "JOIN QUESTIONS q ON ta.question_id = q.id " +
                "JOIN exam_subject_mapping esm ON esm.id = q.exam_subject_mapping_id " +
                "WHERE ta.attempt_id = :attemptId" +
                (subjectId != null ? " AND esm.subject_id = :subjectId" : "");

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("attemptId", attemptId);
        if (subjectId != null) {
            query.setParameter("subjectId", subjectId);
        }
        return getObjectArrayResultList(query);
    }

    public List<Long> getSubmittedAttemptIdsByTestId(Long testId) {
        String sql = "SELECT id " +
                "FROM TEST_ATTEMPTS " +
                "WHERE test_id = :testId " +
                "AND status IN ('SUBMITTED', 'EVALUATED') " +
                "ORDER BY id ASC";

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("testId", testId);
        return getObjectResultList(query).stream()
                .map(value -> ((Number) value).longValue())
                .toList();
    }

    public List<Long> getExamTestIdsPendingAnalytics() {
        String sql = "SELECT DISTINCT ta.test_id " +
                "FROM TEST_ATTEMPTS ta " +
                "JOIN TESTS t ON ta.test_id = t.id " +
                "WHERE t.test_type_id = :examTestTypeId " +
                "AND t.status = 'PUBLISHED' " +
                "AND ta.status IN ('SUBMITTED', 'EVALUATED') " +
                "AND NOT EXISTS (" +
                "    SELECT 1 FROM test_reports tr " +
                "    WHERE tr.attempt_id = ta.id" +
                ") " +
                "ORDER BY ta.test_id ASC";

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("examTestTypeId", EXAM_TEST_TYPE_ID);
        return getObjectResultList(query).stream()
                .map(value -> ((Number) value).longValue())
                .toList();
    }

    // Fetch subject names for a list of subject IDs
    public List<Object[]> getSubjectNames(List<Long> subjectIds) {
        String sql = "SELECT id, name FROM SUBJECTS WHERE id IN (:subjectIds)";
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("subjectIds", subjectIds);
        return getObjectArrayResultList(query);
    }

    // Fetch chapter names for a list of chapter IDs
    public List<Object[]> getChapterNames(List<Long> chapterIds) {
        String sql = "SELECT id, name FROM CHAPTERS WHERE id IN (:chapterIds)";
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("chapterIds", chapterIds);
        return getObjectArrayResultList(query);
    }

    // Fetch topic names for a list of topic IDs
    // Used in weak/strong analysis to get topic name strings
    public List<Object[]> getTopicNames(List<Long> topicIds) {
        String sql = "SELECT id, name FROM TOPICS WHERE id IN (:topicIds)";
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("topicIds", topicIds);
        return getObjectArrayResultList(query);
    }

    // Fetch total students who submitted a test
    public Long getTotalStudentsForTest(Long testId) {
        String sql = "SELECT COUNT(*) FROM TEST_ATTEMPTS WHERE test_id = :testId";
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("testId", testId);
        return ((Number) query.getSingleResult()).longValue();
    }

    // Check if course is subject-only enrollment
    // Returns null if full course, returns subjectId if subject-only
    public Long getEnrolledSubjectIdForAttempt(Long attemptId) {
        String sql = "SELECT c.subject_id " +
                "FROM TEST_ATTEMPTS ta " +
                "JOIN TESTS t ON ta.test_id = t.id " +
                "JOIN COURSES c ON t.course_id = c.id " +
                "WHERE ta.id = :attemptId";

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("attemptId", attemptId);
        List<Object> results = getObjectResultList(query);
        if (results.isEmpty() || results.get(0) == null) return null;
        return ((Number) results.get(0)).longValue();
    }

    // ─────────────────────────────────────────────────────────────
    // DASHBOARD 2 — STUDENT OVERALL
    // ─────────────────────────────────────────────────────────────

    // Fetch last N attempts for a student in an exam — for score trend
    // Column order: attemptId, testId, testName, score, maxScore, percentage, endTime

    public List<Object[]> getScoreTrend(Long studentId, Long courseId, int limit) {
        String sql = "SELECT ta.id, ta.test_id, t.title, ta.score, ta.max_score, " +
                "ta.percentage, ta.end_time " +
                "FROM TEST_ATTEMPTS ta " +
                "JOIN TESTS t ON ta.test_id = t.id " +
                "WHERE ta.student_id = :studentId " +
                "AND t.course_id = :courseId " +
                "AND ta.status = 'SUBMITTED' " +
                "ORDER BY ta.end_time DESC " +
                "LIMIT :limit";

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("studentId", studentId);
        query.setParameter("courseId", courseId);
        query.setParameter("limit", limit);
        return getObjectArrayResultList(query);
    }

    // Fetch subject score trend for subject drilldown
    // Column order: attemptId, testId, testName, marksObtained, maxMarks, endTime
    public List<Object[]> getSubjectScoreTrend(Long studentId, Long subjectId, Long courseId) {
        String sql = "SELECT sr.attempt_id, ta.test_id, t.title, " +
                "sr.marks_obtained, sr.max_marks, ta.end_time " +
                "FROM subject_reports sr " +
                "JOIN exam_subject_mapping esm ON sr.subject_id = esm.id " +
                "JOIN TEST_ATTEMPTS ta ON sr.attempt_id = ta.id " +
                "JOIN TESTS t ON ta.test_id = t.id " +
                "WHERE sr.student_id = :studentId " +
                "AND esm.subject_id = :subjectId " +
                "AND t.course_id = :courseId " +
                "AND sr.question_type = 'NONE' " +
                "ORDER BY ta.end_time ASC";

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("studentId", studentId);
        query.setParameter("subjectId", subjectId);
        query.setParameter("courseId", courseId);
        return getObjectArrayResultList(query);
    }

    // Fetch top 10 students for a test — for leaderboard
    // Column order: rankPosition, fullName, totalScore, studentId
    public List<Object[]> getLeaderboard(Long testId) {
        String sql = "SELECT tr.rank_position, u.full_name, tr.total_score, tr.student_id " +
                "FROM test_reports tr " +
                "JOIN STUDENTS s ON tr.student_id = s.id " +
                "JOIN USERS u ON s.user_id = u.id " +
                "WHERE tr.test_id = :testId " +
                "AND tr.rank_position IS NOT NULL " +
                "ORDER BY tr.rank_position ASC " +
                "LIMIT 10";

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("testId", testId);
        return getObjectArrayResultList(query);
    }

    // Fetch all published tests for an exam — used to find MISSED tests
    // Column order: testId, title, totalMarks, endsAt
    public List<Object[]> getPublishedTestsForCourse(Long courseId) {
        String sql = "SELECT id, title, total_marks, ends_at " +
                "FROM TESTS " +
                "WHERE course_id = :courseId " +
                "AND status = 'PUBLISHED' " +
                "ORDER BY ends_at ASC";

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("courseId", courseId);
        return getObjectArrayResultList(query);
    }

    // Fetch course details — used to derive examId and subject scope
    // Column order: courseId, courseName, examId, examName, subjectId, subjectName, courseTypeName
    public Object[] getCourseDetails(Long courseId) {
        String sql = "SELECT c.id, c.title, c.exam_id, e.name, " +
                "c.subject_id, s.name, ct.name " +
                "FROM COURSES c " +
                "JOIN EXAMS e ON c.exam_id = e.id " +
                "LEFT JOIN SUBJECTS s ON c.subject_id = s.id " +
                "JOIN COURSE_TYPES ct ON c.course_type_id = ct.id " +
                "WHERE c.id = :courseId";

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("courseId", courseId);
        List<Object[]> results = getObjectArrayResultList(query);
        return results.isEmpty() ? null : results.get(0);
    }

    // Fetch all active enrollments for a student
    // Column order: courseId, courseName, examId, examName, subjectId, subjectName, courseTypeName
    public List<Object[]> getStudentEnrollments(Long studentId) {
        String sql = "SELECT c.id, c.title, c.exam_id, e.name, " +
                "c.subject_id, s.name, ct.name " +
                "FROM STUDENT_PURCHASES sp " +
                "JOIN PURCHASE_PLANS pp ON sp.plan_id = pp.id " +
                "JOIN COURSES c ON pp.course_id = c.id " +
                "JOIN EXAMS e ON c.exam_id = e.id " +
                "LEFT JOIN SUBJECTS s ON c.subject_id = s.id " +
                "JOIN COURSE_TYPES ct ON c.course_type_id = ct.id " +
                "WHERE sp.student_id = :studentId " +
                "AND sp.is_active = 1 " +
                "AND (sp.expiry_date IS NULL OR sp.expiry_date > NOW())";

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("studentId", studentId);
        return getObjectArrayResultList(query);
    }

    // ─────────────────────────────────────────────────────────────
    // DASHBOARD 2 — PARENT
    // ─────────────────────────────────────────────────────────────

    // Fetch children for a parent via PARENT_STUDENT_MAPPING
    // Column order: studentId, fullName
    public List<Object[]> getChildrenForParent(Long parentId) {
        String sql = "SELECT s.id, u.full_name " +
                "FROM PARENT_STUDENT_MAPPING psm " +
                "JOIN STUDENTS s ON psm.student_id = s.id " +
                "JOIN USERS u ON s.user_id = u.id " +
                "WHERE psm.parent_id = :parentId";

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("parentId", parentId);
        return getObjectArrayResultList(query);
    }

    // Validate parent has access to a student
    // Used before returning any student data to a parent
    public boolean isParentOfStudent(Long parentId, Long studentId) {
        String sql = "SELECT COUNT(*) FROM PARENT_STUDENT_MAPPING " +
                "WHERE parent_id = :parentId AND student_id = :studentId";

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("parentId", parentId);
        query.setParameter("studentId", studentId);
        return ((Number) query.getSingleResult()).intValue() > 0;
    }
    // Validate student has active enrollment for this course
    public boolean isStudentEnrolledInCourse(Long studentId, Long courseId) {
        String sql = "SELECT COUNT(*) " +
                "FROM STUDENT_PURCHASES sp " +
                "JOIN PURCHASE_PLANS pp ON sp.plan_id = pp.id " +
                "WHERE sp.student_id = :studentId " +
                "AND pp.course_id = :courseId " +
                "AND sp.is_active = 1 " +
                "AND (sp.expiry_date IS NULL OR sp.expiry_date > NOW())";
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("studentId", studentId);
        query.setParameter("courseId", courseId);
        return ((Number) query.getSingleResult()).intValue() > 0;
    }

    public Long countSubmittedAttemptsByStudentAndExam(Long studentId, Long examId) {
        String sql = "SELECT COUNT(*) " +
                "FROM TEST_ATTEMPTS ta " +
                "JOIN TESTS t ON ta.test_id = t.id " +
                "WHERE ta.student_id = :studentId " +
                "AND t.exam_id = :examId " +
                "AND ta.status = 'SUBMITTED'";
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("studentId", studentId);
        query.setParameter("examId", examId);
        return ((Number) query.getSingleResult()).longValue();
    }

    public Long countPublishedTestsByExam(Long examId) {
        String sql = "SELECT COUNT(*) " +
                "FROM TESTS " +
                "WHERE exam_id = :examId " +
                "AND status = 'PUBLISHED'";
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("examId", examId);
        return ((Number) query.getSingleResult()).longValue();
    }

    // Column order: avgPercentage, bestPercentage, totalCorrect, totalAttempted
    public Object[] getStudentExamAggregate(Long studentId, Long examId) {
        String sql = "SELECT AVG(ta.percentage), MAX(ta.percentage), " +
                "COALESCE(SUM(ta.questions_correct), 0), COALESCE(SUM(ta.questions_attempted), 0) " +
                "FROM TEST_ATTEMPTS ta " +
                "JOIN TESTS t ON ta.test_id = t.id " +
                "WHERE ta.student_id = :studentId " +
                "AND t.exam_id = :examId " +
                "AND ta.status = 'SUBMITTED'";
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("studentId", studentId);
        query.setParameter("examId", examId);
        List<Object[]> results = getObjectArrayResultList(query);
        return results.isEmpty() ? null : results.get(0);
    }

    public Integer getBestRankForStudentExam(Long studentId, Long examId) {
        String sql = "SELECT MIN(tr.rank_position) " +
                "FROM test_reports tr " +
                "JOIN TESTS t ON tr.test_id = t.id " +
                "WHERE tr.student_id = :studentId " +
                "AND t.exam_id = :examId " +
                "AND tr.rank_position IS NOT NULL";
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("studentId", studentId);
        query.setParameter("examId", examId);
        Object result = query.getSingleResult();
        return result == null ? null : ((Number) result).intValue();
    }
}
