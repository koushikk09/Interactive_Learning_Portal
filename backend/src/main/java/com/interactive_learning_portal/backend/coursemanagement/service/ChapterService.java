package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.ChapterRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.ChapterResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.Chapter;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.repository.ChapterRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChapterService {

    private final ChapterRepository repository;
    private final SubjectRepository subjectRepository;

    public ChapterService(ChapterRepository repository,
                          SubjectRepository subjectRepository) {
        this.repository = repository;
        this.subjectRepository = subjectRepository;
    }

    // CREATE
    public ChapterResponseDTO saveChapter(ChapterRequestDTO dto) {

        Subject subject = subjectRepository.findById(dto.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        Chapter chapter = new Chapter();
        chapter.setTitle(dto.getTitle());
        chapter.setDescription(dto.getDescription());
        chapter.setDisplayOrder(dto.getDisplayOrder());
        chapter.setIsActive(dto.getIsActive());
        chapter.setCreatedAt(LocalDateTime.now());
        chapter.setSubject(subject);

        Chapter saved = repository.save(chapter);

        return mapToResponseDTO(saved);
    }

    // GET ALL
    public List<ChapterResponseDTO> getAllChapters() {
        return repository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // ===== Mapping Method =====
    private ChapterResponseDTO mapToResponseDTO(Chapter chapter) {

        ChapterResponseDTO dto = new ChapterResponseDTO();

        dto.setId(chapter.getId());
        dto.setTitle(chapter.getTitle());
        dto.setDescription(chapter.getDescription());
        dto.setDisplayOrder(chapter.getDisplayOrder());
        dto.setIsActive(chapter.getIsActive());
        dto.setCreatedAt(chapter.getCreatedAt());

        if (chapter.getSubject() != null) {
            dto.setSubjectId(chapter.getSubject().getId());
            dto.setSubjectName(chapter.getSubject().getName());
        }

        if (chapter.getTopics() != null) {
            dto.setTopicCount(chapter.getTopics().size());
        } else {
            dto.setTopicCount(0);
        }

        return dto;
    }
}