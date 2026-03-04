package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.CourseRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.CourseResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseService {

    private final CourseRepository repository;

    public CourseService(CourseRepository repository) {
        this.repository = repository;
    }

    // CREATE
    public CourseResponseDTO saveCourse(CourseRequestDTO dto) {

        Course course = new Course();
        course.setTitle(dto.getTitle());
        course.setDescription(dto.getDescription());
        course.setThumbnailUrl(dto.getThumbnailUrl());
        course.setPublishedAt(dto.getPublishedAt());
        course.setCreatedBy(dto.getCreatedBy());
        course.setEnrollmentCount(0);
        course.setCreatedAt(LocalDateTime.now());

        Course saved = repository.save(course);

        return mapToResponseDTO(saved);
    }

    // GET ALL
    public List<CourseResponseDTO> getAllCourses() {
        return repository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // GET BY ID
    public CourseResponseDTO getCourseById(Long id) {
        Course course = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + id));

        return mapToResponseDTO(course);
    }

    // DELETE
    public void deleteCourse(Long id) {
        repository.deleteById(id);
    }

    // ===== MAPPING METHOD =====
    private CourseResponseDTO mapToResponseDTO(Course course) {

        CourseResponseDTO dto = new CourseResponseDTO();

        dto.setId(course.getId());
        dto.setTitle(course.getTitle());
        dto.setDescription(course.getDescription());
        dto.setThumbnailUrl(course.getThumbnailUrl());
        dto.setPublishedAt(course.getPublishedAt());
        dto.setCreatedBy(course.getCreatedBy());
        dto.setEnrollmentCount(course.getEnrollmentCount());
        dto.setCreatedAt(course.getCreatedAt());

        if (course.getSubjects() != null) {
            dto.setSubjectCount(course.getSubjects().size());
        } else {
            dto.setSubjectCount(0);
        }

        return dto;
    }
}