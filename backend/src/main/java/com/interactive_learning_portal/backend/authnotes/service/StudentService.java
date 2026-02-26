package com.interactive_learning_portal.backend.authnotes.service;

import com.interactive_learning_portal.backend.authnotes.dto.StudentDTO;
import com.interactive_learning_portal.backend.authnotes.entity.Student;
import com.interactive_learning_portal.backend.authnotes.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;

    //  Get Student using Student ID
    public StudentDTO getStudentById(Long id) {

        log.debug("Fetching student by id: {}", id);

        Student student = studentRepository.findByIdWithUser(id)
                .orElseThrow(() ->
                        new RuntimeException("Student not found with id: " + id));

        return convertToDTO(student);
    }

    //  Get Student using User ID
    public StudentDTO getStudentByUserId(Long userId) {

        log.debug("Fetching student by user id: {}", userId);

        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException("Student not found with user id: " + userId));

        return convertToDTO(student);
    }

    //  ENTITY → DTO CONVERSION
    private StudentDTO convertToDTO(Student student) {

        return StudentDTO.builder()
                .id(student.getId())
                .userId(student.getUser().getId())
                .fullName(student.getUser().getFullName())
                .email(student.getUser().getEmail())
                .gradeLevel(student.getGradeLevel())
                .profileImageUrl(student.getUser().getProfileImageUrl())
                .build();
    }
}