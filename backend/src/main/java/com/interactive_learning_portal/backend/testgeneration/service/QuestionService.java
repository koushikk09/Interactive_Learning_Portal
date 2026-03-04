package com.interactive_learning_portal.backend.testgeneration.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.interactive_learning_portal.backend.testgeneration.entity.Question;
import com.interactive_learning_portal.backend.testgeneration.entity.QuestionOption;
import com.interactive_learning_portal.backend.testgeneration.repository.QuestionRepository;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final CatalogService catalogService;
    private final JdbcTemplate jdbcTemplate;

    public QuestionService(QuestionRepository questionRepository,
                           CatalogService catalogService,
                           JdbcTemplate jdbcTemplate) {
        this.questionRepository = questionRepository;
        this.catalogService = catalogService;
        this.jdbcTemplate = jdbcTemplate;
    }

    public Question saveQuestion(Question question) {
        applyDefaults(question);
        validateQuestionCatalog(question);
        attachQuestionToOptions(question);
        Question saved = questionRepository.save(question);
        enrichNames(saved);
        return saved;
    }

    @Transactional
    public List<Question> saveQuestions(List<Question> questions) {
        if (questions == null || questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questions list cannot be empty");
        }
        questions.forEach(this::applyDefaults);
        questions.forEach(this::validateQuestionCatalog);
        questions.forEach(this::attachQuestionToOptions);
        List<Question> saved = questionRepository.saveAll(questions);
        saved.forEach(this::enrichNames);
        return saved;
    }

    public List<Question> getAllQuestions() {
        List<Question> questions = questionRepository.findAll();
        questions.forEach(this::enrichNames);
        return questions;
    }

    public List<Question> getQuestionsBySubjectAndTopic(Long subjectId, Long topicId) {
        catalogService.validateSubjectAndTopic(subjectId, topicId);
        List<Question> questions = questionRepository.findBySubjectIdAndTopicId(subjectId, topicId);
        questions.forEach(this::enrichNames);
        return questions;
    }

    public List<Question> getQuestionsBySubjectTopicAndChapter(Long subjectId,
                                                               Long topicId,
                                                               Long chapterId) {
        catalogService.validateSubjectTopicAndChapter(subjectId, topicId, chapterId);
        List<Question> questions =
                questionRepository.findBySubjectIdAndTopicIdAndChapterId(subjectId, topicId, Math.toIntExact(chapterId));
        questions.forEach(this::enrichNames);
        return questions;
    }

    private void attachQuestionToOptions(Question question) {
        if (question.getOptions() == null) {
            return;
        }
        for (QuestionOption option : question.getOptions()) {
            option.setQuestion(question);
        }
    }

    private void validateQuestionCatalog(Question question) {
        if (question.getSubjectId() == null || question.getTopicId() == null || question.getChapterId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "subjectId, topicId and chapterId are required");
        }
        catalogService.validateSubjectTopicAndChapter(
                question.getSubjectId().longValue(),
                question.getTopicId().longValue(),
                question.getChapterId().longValue()
        );
    }

    private void applyDefaults(Question question) {
        if (question.getCourseId() == null) {
            question.setCourseId(1);
        }
        if (question.getCreatedBy() == null) {
            question.setCreatedBy(1L);
        }
    }

    private void enrichNames(Question question) {
        if (question == null) {
            return;
        }
        if (question.getSubjectId() != null) {
            question.setSubjectName(
                    jdbcTemplate.query(
                            "SELECT name FROM subjects WHERE id = ?",
                            rs -> rs.next() ? rs.getString("name") : null,
                            question.getSubjectId()
                    )
            );
        }
        if (question.getTopicId() != null) {
            question.setTopicName(
                    jdbcTemplate.query(
                            "SELECT title FROM topics WHERE id = ?",
                            rs -> rs.next() ? rs.getString("title") : null,
                            question.getTopicId()
                    )
            );
        }
        if (question.getChapterId() != null) {
            question.setChapterName(
                    jdbcTemplate.query(
                            "SELECT title FROM chapters WHERE id = ?",
                            rs -> rs.next() ? rs.getString("title") : null,
                            question.getChapterId()
                    )
            );
        }
    }
}
