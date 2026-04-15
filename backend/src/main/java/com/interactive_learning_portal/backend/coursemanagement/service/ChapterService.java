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
public class ChapterService {

    private final ChapterRepository chapterRepository;
    private final TopicRepository topicRepository;
    private final JdbcTemplate jdbcTemplate;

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
        try {
            List<Chapter> chapters = chapterRepository.findByTopicId(topicId);
            if (chapters != null && !chapters.isEmpty()) {
                return chapters.stream()
                        .map(this::mapToDTO)
                        .toList();
            }
        } catch (Exception ignored) {
            // fall back to question-driven lookup below
        }

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT DISTINCT q.chapter_id AS chapter_id " +
                        "FROM questions q " +
                        "WHERE q.topic_id = ? AND q.chapter_id IS NOT NULL " +
                        "ORDER BY q.chapter_id",
                topicId
        );

        Map<Long, ChapterResponseDTO> chapters = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            Long chapterId = row.get("chapter_id") == null ? null : ((Number) row.get("chapter_id")).longValue();
            if (chapterId == null || chapters.containsKey(chapterId)) {
                continue;
            }
            ChapterResponseDTO dto = new ChapterResponseDTO();
            dto.setId(chapterId);
            dto.setName("Chapter " + chapterId);
            dto.setDisplayOrder(null);
            dto.setTopicId(topicId);
            chapters.put(chapterId, dto);
        }

        return chapters.values().stream().filter(Objects::nonNull).toList();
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
