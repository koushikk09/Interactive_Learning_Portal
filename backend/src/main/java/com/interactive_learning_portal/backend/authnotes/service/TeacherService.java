package com.interactive_learning_portal.backend.authnotes.service;

import com.interactive_learning_portal.backend.authnotes.dto.TeacherDTO;
import com.interactive_learning_portal.backend.authnotes.entity.Teacher;
import com.interactive_learning_portal.backend.authnotes.repository.TeacherRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class TeacherService {

    private final TeacherRepository teacherRepository;

    // ================= GET BY TEACHER ID =================
    public TeacherDTO getTeacherById(Long id) {

        log.debug("Fetching teacher by id: {}", id);

        Teacher teacher = teacherRepository.findByIdWithUser(id)
                .orElseThrow(() ->
                        new RuntimeException("Teacher not found with id: " + id));

        return convertToDTO(teacher);
    }

    // ================= GET BY USER ID =================
    public TeacherDTO getTeacherByUserId(Long userId) {

        log.debug("Fetching teacher by user id: {}", userId);

        Teacher teacher = teacherRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException("Teacher not found with user id: " + userId));

        return convertToDTO(teacher);
    }

    // ================= NEW: GET TEACHERS BY SUBJECT =================
    public List<TeacherDTO> getTeachersBySubjectId(Long subjectId) {

        log.debug("Fetching approved teachers for subject id: {}", subjectId);

        List<Teacher> teachers =
                teacherRepository.findApprovedTeachersBySubjectId(subjectId);

        return teachers.stream()
                .map(this::convertToDTO)
                .toList();
    }

    // ================= ENTITY → DTO =================
    private TeacherDTO convertToDTO(Teacher teacher) {

        return TeacherDTO.builder()
                .id(teacher.getId())
                .userId(teacher.getUser().getId())
                .fullName(teacher.getUser().getFullName())
                .email(teacher.getUser().getEmail())
                .qualification(teacher.getQualification())
                .subjects(
                        teacher.getSubjects().stream()
                                .map(subject -> subject.getName())
                                .toList()
                )
                .experienceYears(teacher.getExperienceYears())
                .profileImageUrl(teacher.getUser().getProfileImageUrl())
                .build();
    }
}