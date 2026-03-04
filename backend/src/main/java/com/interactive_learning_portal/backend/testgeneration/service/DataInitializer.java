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
    public void run(String... args) {
        seedTestTypes();
        if (questionRepository.count() > 0) {
            return;
        }

        List<Question> seedQuestions = new ArrayList<>();
        seedQuestions.add(buildQuestion(
                1, 1, 1, 1, 1L,
                "What is the determinant of [[1,2],[3,4]]?",
                "MEDIUM",
                "Use ad-bc.",
                List.of("-2", "2", "10", "0"),
                0
        ));
        seedQuestions.add(buildQuestion(
                1, 1, 1, 1, 1L,
                "Which matrix is an identity matrix of order 2?",
                "EASY",
                "Diagonal has ones and others are zero.",
                List.of("[[1,0],[0,1]]", "[[0,1],[1,0]]", "[[1,1],[1,1]]", "[[0,0],[0,0]]"),
                0
        ));
        seedQuestions.add(buildQuestion(
                1, 1, 2, 2, 1L,
                "Roots of x^2 - 5x + 6 = 0 are:",
                "EASY",
                "Factorize the equation.",
                List.of("2 and 3", "1 and 6", "-2 and -3", "3 and 6"),
                0
        ));
        seedQuestions.add(buildQuestion(
                1, 2, 4, 4, 1L,
                "For a projectile, the path followed is:",
                "MEDIUM",
                "Think of a quadratic relation.",
                List.of("Parabola", "Circle", "Straight line", "Ellipse"),
                0
        ));

        questionService.saveQuestions(seedQuestions);
    }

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

    private Question buildQuestion(Integer courseId,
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
}
