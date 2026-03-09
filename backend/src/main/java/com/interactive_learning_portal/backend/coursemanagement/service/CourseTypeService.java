package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.*;
import com.interactive_learning_portal.backend.coursemanagement.dto.CourseTypeRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.CourseTypeResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.CourseType;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseTypeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseTypeService {

    private final CourseTypeRepository repository;

    public CourseTypeService(CourseTypeRepository repository) {
        this.repository = repository;
    }

    public CourseTypeResponseDTO createCourseType(CourseTypeRequestDTO request) {

        CourseType type = new CourseType();
        type.setName(request.getName());

        repository.save(type);

        return new CourseTypeResponseDTO(type.getId(), type.getName());
    }

    public List<CourseTypeResponseDTO> getAllCourseTypes() {

        return repository.findAll()
                .stream()
                .map(t -> new CourseTypeResponseDTO(t.getId(), t.getName()))
                .collect(Collectors.toList());
    }
}