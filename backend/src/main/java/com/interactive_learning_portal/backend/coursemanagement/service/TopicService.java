package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.TopicRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.TopicResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.Topic;
import com.interactive_learning_portal.backend.coursemanagement.entity.Chapter;
import com.interactive_learning_portal.backend.coursemanagement.repository.TopicRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.ChapterRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TopicService {

    private final TopicRepository repository;
    private final ChapterRepository chapterRepository;

    public TopicService(TopicRepository repository,
                        ChapterRepository chapterRepository) {
        this.repository = repository;
        this.chapterRepository = chapterRepository;
    }

    // CREATE
    public TopicResponseDTO saveTopic(TopicRequestDTO dto) {

        Chapter chapter = chapterRepository.findById(dto.getChapterId())
                .orElseThrow(() -> new RuntimeException("Chapter not found"));

        Topic topic = new Topic();
        topic.setTitle(dto.getTitle());
        topic.setDescription(dto.getDescription());
        topic.setDisplayOrder(dto.getDisplayOrder());
        topic.setWorkbookUrl(dto.getWorkbookUrl());
        topic.setNotesUrl(dto.getNotesUrl());
        topic.setIsDemo(dto.getIsDemo());
        topic.setIsActive(dto.getIsActive());
        topic.setCreatedAt(LocalDateTime.now());
        topic.setChapter(chapter);

        Topic saved = repository.save(topic);

        return mapToResponseDTO(saved);
    }

    // GET ALL
    public List<TopicResponseDTO> getAllTopics() {
        return repository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // ===== Mapping Method =====
    private TopicResponseDTO mapToResponseDTO(Topic topic) {

        TopicResponseDTO dto = new TopicResponseDTO();

        dto.setId(topic.getId());
        dto.setTitle(topic.getTitle());
        dto.setDescription(topic.getDescription());
        dto.setDisplayOrder(topic.getDisplayOrder());
        dto.setWorkbookUrl(topic.getWorkbookUrl());
        dto.setNotesUrl(topic.getNotesUrl());
        dto.setIsDemo(topic.getIsDemo());
        dto.setIsActive(topic.getIsActive());
        dto.setCreatedAt(topic.getCreatedAt());

        if (topic.getChapter() != null) {
            dto.setChapterId(topic.getChapter().getId());
            dto.setChapterTitle(topic.getChapter().getTitle());
        }

        if (topic.getVideos() != null) {
            dto.setVideoCount(topic.getVideos().size());
        } else {
            dto.setVideoCount(0);
        }

        return dto;
    }
}