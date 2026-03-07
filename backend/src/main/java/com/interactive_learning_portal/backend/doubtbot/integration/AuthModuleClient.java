package com.interactive_learning_portal.backend.doubtbot.integration;

import com.interactive_learning_portal.backend.authnotes.service.StudentService;
import com.interactive_learning_portal.backend.authnotes.service.TeacherService;
import com.interactive_learning_portal.backend.authnotes.dto.StudentDTO;
import com.interactive_learning_portal.backend.authnotes.dto.TeacherDTO;
import com.interactive_learning_portal.backend.doubtbot.dto.StudentInfoDTO;
import com.interactive_learning_portal.backend.doubtbot.dto.TeacherInfoDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Bridges the doubtbot module to the auth-notes module.
 * Since all modules run in the same Spring Boot app (port 8080),
 * we inject services directly — no HTTP calls needed.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AuthModuleClient {

    private final StudentService studentService;
    private final TeacherService teacherService;

    public StudentInfoDTO getStudentById(Long studentId) {
        try {
            log.debug("Fetching student info for id: {}", studentId);
            StudentDTO dto = studentService.getStudentById(studentId);
            if (dto == null) return null;

            StudentInfoDTO info = new StudentInfoDTO();
            info.setId(dto.getId());
            info.setUserId(dto.getUserId());
            info.setFullName(dto.getFullName());
            info.setEmail(dto.getEmail());
            info.setProfileImageUrl(dto.getProfileImageUrl());
            info.setGradeLevel(dto.getGradeLevel());
            return info;

        } catch (Exception e) {
            log.warn("Student not found for id: {} - {}", studentId, e.getMessage());
            return null;
        }
    }

    public TeacherInfoDTO getTeacherById(Long teacherId) {
        try {
            log.debug("Fetching teacher info for id: {}", teacherId);
            TeacherDTO dto = teacherService.getTeacherById(teacherId);
            if (dto == null) return null;

            TeacherInfoDTO info = new TeacherInfoDTO();
            info.setId(dto.getId());
            info.setUserId(dto.getUserId());
            info.setFullName(dto.getFullName());
            info.setEmail(dto.getEmail());
            info.setProfileImageUrl(dto.getProfileImageUrl());
            info.setQualification(dto.getQualification());
            info.setSpecialization(dto.getSpecialization());
            return info;

        } catch (Exception e) {
            log.warn("Teacher not found for id: {} - {}", teacherId, e.getMessage());
            return null;
        }
    }
}