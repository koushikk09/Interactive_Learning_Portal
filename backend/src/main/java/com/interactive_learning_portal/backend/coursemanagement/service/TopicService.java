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

    public TopicResponseDTO createTopic(TopicRequestDTO dto) {

        Subject subject = subjectRepository.findById(dto.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        Topic topic = new Topic();
        topic.setName(dto.getName());
        topic.setDisplayOrder(dto.getDisplayOrder());
        topic.setSubject(subject);

        Topic saved = topicRepository.save(topic);

        TopicResponseDTO response = new TopicResponseDTO();
        response.setId(saved.getId());
        response.setName(saved.getName());
        response.setDisplayOrder(saved.getDisplayOrder());
        response.setSubjectId(subject.getId());

        return response;
    }

    public List<Topic> getTopicsBySubject(Long subjectId) {
        return topicRepository.findBySubjectId(subjectId);
    }
}