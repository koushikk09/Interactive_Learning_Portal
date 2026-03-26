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

    // CREATE
    public ChapterResponseDTO createChapter(ChapterRequestDTO dto) {

        Topic topic = topicRepository.findById(dto.getTopicId())
                .orElseThrow(() -> new RuntimeException("Topic not found"));

        Chapter chapter = new Chapter();
        chapter.setName(dto.getName());
        chapter.setDisplayOrder(dto.getDisplayOrder());
        chapter.setTopic(topic);

        Chapter saved = chapterRepository.save(chapter);

        return mapToDTO(saved);
    }

    // GET
    public List<ChapterResponseDTO> getChaptersByTopic(Long topicId) {

        List<Chapter> chapters = chapterRepository.findByTopicId(topicId);

        return chapters.stream()
                .map(this::mapToDTO)
                .toList();
    }

    // UPDATE
    public ChapterResponseDTO updateChapter(Long id, ChapterRequestDTO dto) {

        Chapter chapter = chapterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chapter not found"));

        chapter.setName(dto.getName());
        chapter.setDisplayOrder(dto.getDisplayOrder());

        if (dto.getTopicId() != null) {
            Topic topic = topicRepository.findById(dto.getTopicId())
                    .orElseThrow(() -> new RuntimeException("Topic not found"));
            chapter.setTopic(topic);
        }

        Chapter updated = chapterRepository.save(chapter);

        return mapToDTO(updated);
    }

    // DELETE
    public void deleteChapter(Long id) {

        Chapter chapter = chapterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chapter not found"));

        chapterRepository.delete(chapter);
    }

    // MAPPER
    private ChapterResponseDTO mapToDTO(Chapter chapter) {

        ChapterResponseDTO dto = new ChapterResponseDTO();
        dto.setId(chapter.getId());
        dto.setName(chapter.getName());
        dto.setDisplayOrder(chapter.getDisplayOrder());
        dto.setTopicId(chapter.getTopic().getId());

        return dto;
    }
}
