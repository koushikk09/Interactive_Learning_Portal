package com.interactive_learning_portal.backend.performanceanalytics.repository;
// custom native queries
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.util.List;

@Repository
public class AnalyticsQueryRepository {

    @Autowired
    private EntityManager entityManager;

    // Fetch test metadata: attempt + test + exam + course
    // Used to build testInfo block in response
    public Object[] getTestMetadata(Long attemptId) {
        String sql = "SELECT ta.id, ta.test_id, t.title, t.exam_id, e.name, t.course_id, c.title, " +
                "ta.start_time, ta.end_time, ta.time_taken_seconds, t.duration_minutes, " +
                "ta.score, ta.max_score, ta.percentage, ta.questions_attempted, " +
                "ta.questions_correct, ta.questions_incorrect, ta.questions_skipped, " +
                "ta.total_questions, ta.student_id " +
                "FROM TEST_ATTEMPTS ta " +
                "JOIN TESTS t ON ta.test_id = t.id " +
                "JOIN EXAMS e ON t.exam_id = e.id " +
                "JOIN COURSES c ON t.course_id = c.id " +
                "WHERE ta.id = :attemptId";

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("attemptId", attemptId);

        List<Object[]> results = query.getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    // Fetch all answers with question metadata for one attempt
    // Core query — every analytics computation starts from this data
    // subjectId is optional — if null, returns all subjects
    public List<Object[]> getAnswersWithQuestions(Long attemptId, Long subjectId) {
        String sql = "SELECT ta.id, ta.question_id, q.subject_id, q.chapter_id, q.topic_id, " +
                "q.difficulty, q.question_type, ta.is_correct, ta.marks_obtained, " +
                "ta.max_marks, COALESCE(ta.time_spent_seconds, 0) " +
                "FROM TEST_ANSWERS ta " +
                "JOIN QUESTIONS q ON ta.question_id = q.id " +
                "WHERE ta.attempt_id = :attemptId" +
                (subjectId != null ? " AND q.subject_id = :subjectId" : "");

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("attemptId", attemptId);
        if (subjectId != null) {
            query.setParameter("subjectId", subjectId);
        }

        return query.getResultList();
    }

    // Fetch subject names for a list of subject IDs
    // Used to map subjectId → subjectName in the response
    public List<Object[]> getSubjectNames(List<Long> subjectIds) {
        String sql = "SELECT id, name FROM SUBJECTS WHERE id IN (:subjectIds)";

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("subjectIds", subjectIds);
        return query.getResultList();
    }

    // Fetch chapter names for a list of chapter IDs
    // Used to map chapterId → chapterName in the response
    public List<Object[]> getChapterNames(List<Long> chapterIds) {
        String sql = "SELECT id, name FROM CHAPTERS WHERE id IN (:chapterIds)";

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("chapterIds", chapterIds);
        return query.getResultList();
    }

    // Fetch total students who submitted a test
    // Used by rank computation job
    public Long getTotalStudentsForTest(Long testId) {
        String sql = "SELECT COUNT(*) FROM TEST_ATTEMPTS WHERE test_id = :testId";

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("testId", testId);
        return ((Number) query.getSingleResult()).longValue();
    }
}
