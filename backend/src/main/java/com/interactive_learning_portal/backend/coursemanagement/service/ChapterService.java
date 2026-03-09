package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.*;
import com.interactive_learning_portal.backend.coursemanagement.entity.*;
import com.interactive_learning_portal.backend.coursemanagement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChapterService {

    private final ChapterRepository chapterRepository;
    private final TopicRepository topicRepository;

    public ChapterResponseDTO createChapter(ChapterRequestDTO dto) {

        Topic topic = topicRepository.findById(dto.getTopicId())
                .orElseThrow(() -> new RuntimeException("Topic not found"));

        Chapter chapter = new Chapter();
        chapter.setName(dto.getName());
        chapter.setDisplayOrder(dto.getDisplayOrder());
        chapter.setTopic(topic);

        Chapter saved = chapterRepository.save(chapter);

        ChapterResponseDTO response = new ChapterResponseDTO();
        response.setId(saved.getId());
        response.setName(saved.getName());
        response.setDisplayOrder(saved.getDisplayOrder());
        response.setTopicId(topic.getId());

        return response;
    }

    public List<Chapter> getChaptersByTopic(Long topicId) {
        return chapterRepository.findByTopicId(topicId);
    }
}