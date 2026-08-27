/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Contains business logic for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.interactive_learning_portal.backend.testgeneration.entity.Question;
import com.interactive_learning_portal.backend.testgeneration.entity.QuestionOption;
import com.interactive_learning_portal.backend.testgeneration.repository.QuestionRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final QuestionRepository questionRepository;
    private final QuestionService questionService;
    private final JdbcTemplate jdbcTemplate;

    public DataInitializer(QuestionRepository questionRepository,
                           QuestionService questionService,
                           JdbcTemplate jdbcTemplate) {
        this.questionRepository = questionRepository;
        this.questionService = questionService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    // Purpose: Handles the run operation for this feature.
    // Inputs: String... args
    // Output: void
    public void run(String... args) {
        seedTestTypes();
        if (questionRepository.count() > 0) {
            return;
        }

        List<CatalogTriple> triples = loadValidCatalogTriples();
        if (triples.isEmpty()) {
            return;
        }

        List<Question> seedQuestions = new ArrayList<>();
        CatalogTriple t1 = triples.get(0);
        seedQuestions.add(buildQuestion(
                t1.examId().intValue(),
                t1.courseId().intValue(), t1.subjectId().intValue(), t1.chapterId().intValue(), t1.topicId().intValue(), 1L,
                "What is the determinant of [[1,2],[3,4]]?",
                "MEDIUM",
                "Use ad-bc.",
                List.of("-2", "2", "10", "0"),
                0
        ));
        CatalogTriple t2 = triples.size() > 1 ? triples.get(1) : t1;
        seedQuestions.add(buildQuestion(
                t2.examId().intValue(),
                t2.courseId().intValue(), t2.subjectId().intValue(), t2.chapterId().intValue(), t2.topicId().intValue(), 1L,
                "Which matrix is an identity matrix of order 2?",
                "EASY",
                "Diagonal has ones and others are zero.",
                List.of("[[1,0],[0,1]]", "[[0,1],[1,0]]", "[[1,1],[1,1]]", "[[0,0],[0,0]]"),
                0
        ));
        CatalogTriple t3 = triples.size() > 2 ? triples.get(2) : t1;
        seedQuestions.add(buildQuestion(
                t3.examId().intValue(),
                t3.courseId().intValue(), t3.subjectId().intValue(), t3.chapterId().intValue(), t3.topicId().intValue(), 1L,
                "Roots of x^2 - 5x + 6 = 0 are:",
                "EASY",
                "Factorize the equation.",
                List.of("2 and 3", "1 and 6", "-2 and -3", "3 and 6"),
                0
        ));
        CatalogTriple t4 = triples.size() > 3 ? triples.get(3) : t1;
        seedQuestions.add(buildQuestion(
                t4.examId().intValue(),
                t4.courseId().intValue(), t4.subjectId().intValue(), t4.chapterId().intValue(), t4.topicId().intValue(), 1L,
                "For a projectile, the path followed is:",
                "MEDIUM",
                "Think of a quadratic relation.",
                List.of("Parabola", "Circle", "Straight line", "Ellipse"),
                0
        ));

        questionService.saveQuestions(seedQuestions);
    }

    // Purpose: Handles the loadValidCatalogTriples operation for this feature.
    // Inputs: None
    // Output: List<CatalogTriple>
    private List<CatalogTriple> loadValidCatalogTriples() {
        return jdbcTemplate.query(
                "SELECT cr.exam_id AS exam_id, " +
                        "cr.id AS course_id, " +
                        "s.subject_id AS subject_id, " +
                        "t.id AS topic_id, " +
                        "c.id AS chapter_id " +
                        "FROM subject s " +
                        "JOIN courses cr ON cr.subject_id = s.subject_id " +
                        "JOIN topics t ON t.subject_id = s.subject_id " +
                        "JOIN chapters c ON c.topic_id = t.id " +
                        "ORDER BY s.subject_id, t.id, c.id, cr.id " +
                        "LIMIT 10",
                (rs, rowNum) -> new CatalogTriple(
                        rs.getLong("exam_id"),
                        rs.getLong("course_id"),
                        rs.getLong("subject_id"),
                        rs.getLong("topic_id"),
                        rs.getLong("chapter_id")
                )
        );
    }

    // Purpose: Handles the seedTestTypes operation for this feature.
    // Inputs: None
    // Output: void
    private void seedTestTypes() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM test_types", Integer.class);
        if (count != null && count > 0) {
            return;
        }

        jdbcTemplate.update(
                "INSERT INTO test_types (id, name, display_name, description, is_active) VALUES (1, 'PRACTICE', 'Practice Test', 'Practice mode test', true)");
        jdbcTemplate.update(
                "INSERT INTO test_types (id, name, display_name, description, is_active) VALUES (2, 'CUSTOM', 'Custom Test', 'Custom mode test', true)");
        jdbcTemplate.update(
                "INSERT INTO test_types (id, name, display_name, description, is_active) VALUES (3, 'EXAM', 'Exam Test', 'Exam mode test', true)");
    }

    // Purpose: Handles the buildQuestion operation for this feature.
    // Inputs: Integer examId, Integer courseId, Integer subjectId, Integer chapterId, Integer topicId, Long createdBy, String text, String difficulty, String hint, List<String> options, int correctIndex
    // Output: Question
    private Question buildQuestion(Integer examId,
                                   Integer courseId,
                                   Integer subjectId,
                                   Integer chapterId,
                                   Integer topicId,
                                   Long createdBy,
                                   String text,
                                   String difficulty,
                                   String hint,
                                   List<String> options,
                                   int correctIndex) {
        Question q = new Question();
        q.setExamId(examId);
        q.setCourseId(courseId);
        q.setSubjectId(subjectId);
        q.setChapterId(chapterId);
        q.setTopicId(topicId);
        q.setCreatedBy(createdBy);
        q.setQuestionText(text);
        q.setDifficulty(difficulty);
        q.setQuestionType("MCQ");
        q.setHint(hint);
        q.setMarks(1);

        List<QuestionOption> optionEntities = new ArrayList<>();
        for (int i = 0; i < options.size(); i++) {
            QuestionOption option = new QuestionOption();
            option.setOptionText(options.get(i));
            option.setCorrect(i == correctIndex);
            option.setQuestion(q);
            optionEntities.add(option);
        }
        q.setOptions(optionEntities);
        return q;
    }

    private record CatalogTriple(Long examId, Long courseId, Long subjectId, Long topicId, Long chapterId) {
    }
}
