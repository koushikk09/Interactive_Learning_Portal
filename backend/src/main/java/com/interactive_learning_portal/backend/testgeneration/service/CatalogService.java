package com.interactive_learning_portal.backend.testgeneration.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.interactive_learning_portal.backend.coursemanagement.entity.Chapter;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.entity.Topic;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;

@Service
public class CatalogService {

    private final SubjectRepository subjectRepository;
    private final JdbcTemplate jdbcTemplate;

    public CatalogService(SubjectRepository subjectRepository,
            JdbcTemplate jdbcTemplate) {
        this.subjectRepository = subjectRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }

    public List<Topic> getTopicsBySubject(Long subjectId) {
        validateSubject(subjectId);
        return jdbcTemplate.query(
                "SELECT t.id, t.title " +
                        "FROM TOPICS t " +
                        "JOIN CHAPTERS c ON c.id = t.chapter_id " +
                        "WHERE c.subject_id = ? " +
                        "ORDER BY t.id",
                (rs, rowNum) -> {
                    Topic topic = new Topic();
                    topic.setId(rs.getLong("id"));
                    topic.setTitle(rs.getString("title"));
                    return topic;
                },
                subjectId
        );
    }

    public List<Chapter> getChaptersByTopic(Long subjectId, Long topicId) {
        validateSubjectAndTopic(subjectId, topicId);
        return jdbcTemplate.query(
                "SELECT c.id, c.title " +
                        "FROM CHAPTERS c " +
                        "JOIN TOPICS t ON t.chapter_id = c.id " +
                        "WHERE t.id = ? AND c.subject_id = ? " +
                        "ORDER BY c.id",
                (rs, rowNum) -> {
                    Chapter chapter = new Chapter();
                    chapter.setId(rs.getLong("id"));
                    chapter.setTitle(rs.getString("title"));
                    return chapter;
                },
                topicId,
                subjectId
        );
    }

    public List<Chapter> getChaptersBySubjectAndTopic(Long subjectId, Long topicId) {
        return getChaptersByTopic(subjectId, topicId);
    }

    public Subject validateSubject(Long subjectId) {
        return subjectRepository.findById(subjectId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "Invalid subjectId: " + subjectId));
    }

    public Topic validateSubjectAndTopic(Long subjectId, Long topicId) {
        Subject subject = validateSubject(subjectId);
        Integer topicCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM TOPICS WHERE id = ?",
                Integer.class,
                topicId
        );
        if (topicCount == null || topicCount == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid topicId: " + topicId);
        }

        Integer scopedTopicCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) " +
                        "FROM TOPICS t " +
                        "JOIN CHAPTERS c ON c.id = t.chapter_id " +
                        "WHERE t.id = ? AND c.subject_id = ?",
                Integer.class,
                topicId,
                subject.getId()
        );
        if (scopedTopicCount == null || scopedTopicCount == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Topic does not belong to subject");
        }

        Topic topic = new Topic();
        topic.setId(topicId);
        topic.setSubject(subject);
        return topic;
    }

    public Chapter validateSubjectTopicAndChapter(Long subjectId,
            Long topicId,
            Long chapterId) {
        validateSubjectAndTopic(subjectId, topicId);

        Integer chapterCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM CHAPTERS WHERE id = ?",
                Integer.class,
                chapterId
        );
        if (chapterCount == null || chapterCount == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid chapterId: " + chapterId);
        }

        List<Chapter> chapters = jdbcTemplate.query(
                "SELECT c.id, c.title " +
                        "FROM CHAPTERS c " +
                        "JOIN TOPICS t ON t.chapter_id = c.id " +
                        "WHERE c.id = ? AND t.id = ? AND c.subject_id = ?",
                (rs, rowNum) -> {
                    Chapter chapter = new Chapter();
                    chapter.setId(rs.getLong("id"));
                    chapter.setTitle(rs.getString("title"));
                    return chapter;
                },
                chapterId,
                topicId,
                subjectId
        );
        if (chapters.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Chapter does not belong to topic");
        }

        return chapters.get(0);
    }
}
