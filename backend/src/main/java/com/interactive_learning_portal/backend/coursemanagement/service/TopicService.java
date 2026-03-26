package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.*;
import com.interactive_learning_portal.backend.coursemanagement.entity.*;
import com.interactive_learning_portal.backend.coursemanagement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TopicService {

    private final TopicRepository topicRepository;
    private final SubjectRepository subjectRepository;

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

        List<Topic> topics = topicRepository.findBySubjectId(subjectId);

        return topics.stream()
                .map(this::mapToDTO)
                .toList();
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