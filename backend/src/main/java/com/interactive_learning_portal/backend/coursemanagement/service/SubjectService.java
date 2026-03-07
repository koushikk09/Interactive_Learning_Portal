package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.SubjectRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.SubjectResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SubjectService {

    private final SubjectRepository repository;
    private final CourseRepository courseRepository;

    public SubjectService(SubjectRepository repository,
                          CourseRepository courseRepository) {
        this.repository = repository;
        this.courseRepository = courseRepository;
    }

    // CREATE
    public SubjectResponseDTO saveSubject(SubjectRequestDTO dto) {

        Course course = courseRepository.findById(dto.getCourseId())
                .orElseThrow(() -> new RuntimeException("Course not found"));

        Subject subject = new Subject();
        subject.setName(dto.getName());
        subject.setDescription(dto.getDescription());
        subject.setIconUrl(dto.getIconUrl());
        subject.setDisplayOrder(dto.getDisplayOrder());
        subject.setIsActive(dto.getIsActive());
        subject.setCreatedAt(LocalDateTime.now());
        subject.setCourse(course);

        Subject saved = repository.save(subject);

        return mapToResponseDTO(saved);
    }

    // GET ALL
    public List<SubjectResponseDTO> getAllSubjects() {
        return repository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // GET BY ID
    public SubjectResponseDTO getSubjectById(Long id) {
        Subject subject = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subject not found with id: " + id));

        return mapToResponseDTO(subject);
    }
    public Subject getSubjectEntityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Subject not found with id: " + id));
    }

    public List<SubjectResponseDTO> getUniqueSubjects() {
        return repository.findDistinctSubjectsByName()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // ===== MAPPING METHOD =====
    private SubjectResponseDTO mapToResponseDTO(Subject subject) {

        SubjectResponseDTO dto = new SubjectResponseDTO();
        dto.setId(subject.getId());
        dto.setName(subject.getName());
        dto.setDescription(subject.getDescription());
        dto.setIconUrl(subject.getIconUrl());
        dto.setDisplayOrder(subject.getDisplayOrder());
        dto.setIsActive(subject.getIsActive());
        dto.setCreatedAt(subject.getCreatedAt());

        if (subject.getCourse() != null) {
            dto.setCourseId(subject.getCourse().getId());
            dto.setCourseName(subject.getCourse().getTitle());
        }

        return dto;
    }
}