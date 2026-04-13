package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.*;
import com.interactive_learning_portal.backend.coursemanagement.entity.*;
import com.interactive_learning_portal.backend.coursemanagement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class TopicService {

    private final TopicRepository topicRepository;
    private final SubjectRepository subjectRepository;
    private final JdbcTemplate jdbcTemplate;

    // CREATE
    public TopicResponseDTO createTopic(TopicRequestDTO dto) {

        Subject subject = subjectRepository.findById(dto.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        Topic topic = new Topic();
        topic.setName(dto.getName());
        topic.setDisplayOrder(dto.getDisplayOrder());
        topic.setSubject(subject);

        Topic saved = topicRepository.save(topic);

        return mapToDTO(saved);
    }

    // GET
    public List<TopicResponseDTO> getTopicsBySubject(Long subjectId) {
        try {
            List<Topic> topics = topicRepository.findBySubjectId(subjectId);
            if (topics != null && !topics.isEmpty()) {
                return topics.stream()
                        .map(this::mapToDTO)
                        .toList();
            }
        } catch (Exception ignored) {
            // fall back to question-driven lookup below
        }

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT DISTINCT q.topic_id AS topic_id " +
                        "FROM questions q " +
                        "WHERE q.subject_id = ? AND q.topic_id IS NOT NULL " +
                        "ORDER BY q.topic_id",
                subjectId
        );

        Map<Long, TopicResponseDTO> topics = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            Long topicId = row.get("topic_id") == null ? null : ((Number) row.get("topic_id")).longValue();
            if (topicId == null || topics.containsKey(topicId)) {
                continue;
            }
            TopicResponseDTO dto = new TopicResponseDTO();
            dto.setId(topicId);
            dto.setName("Topic " + topicId);
            dto.setDisplayOrder(null);
            dto.setSubjectId(subjectId);
            topics.put(topicId, dto);
        }

        return topics.values().stream().filter(Objects::nonNull).toList();
    }

    // UPDATE
    public TopicResponseDTO updateTopic(Long id, TopicRequestDTO dto) {

        Topic topic = topicRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Topic not found"));

        topic.setName(dto.getName());
        topic.setDisplayOrder(dto.getDisplayOrder());

        if (dto.getSubjectId() != null) {
            Subject subject = subjectRepository.findById(dto.getSubjectId())
                    .orElseThrow(() -> new RuntimeException("Subject not found"));
            topic.setSubject(subject);
        }

        Topic updated = topicRepository.save(topic);

        return mapToDTO(updated);
    }

    // DELETE
    public void deleteTopic(Long id) {

        Topic topic = topicRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Topic not found"));

        topicRepository.delete(topic);
    }

    // MAPPER
    private TopicResponseDTO mapToDTO(Topic topic) {

        TopicResponseDTO dto = new TopicResponseDTO();
        dto.setId(topic.getId());
        dto.setName(topic.getName());
        dto.setDisplayOrder(topic.getDisplayOrder());
        dto.setSubjectId(topic.getSubject().getId());

        return dto;
    }
}
