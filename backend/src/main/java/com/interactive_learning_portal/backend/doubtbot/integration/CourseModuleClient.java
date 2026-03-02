package com.interactive_learning_portal.backend.doubtbot.integration;

import com.interactive_learning_portal.backend.coursemanagement.service.SubjectService;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.doubtbot.dto.SubjectInfoDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Bridges the doubtbot module to the course-management module.
 * Since all modules run in the same Spring Boot app (port 8080),
 * we inject services directly — no HTTP calls needed.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CourseModuleClient {

    private final SubjectService subjectService;

    public SubjectInfoDTO getSubjectById(Long subjectId) {
        try {
            log.debug("Fetching subject info for id: {}", subjectId);
            Subject subject = subjectService.getSubjectEntityById(subjectId);
            if (subject == null) return null;

            SubjectInfoDTO info = new SubjectInfoDTO();
            info.setId(subject.getId());
            info.setName(subject.getName());
            info.setDescription(subject.getDescription());

            if (subject.getCourse() != null) {
                info.setCourseId(subject.getCourse().getId());
                info.setCourseName(subject.getCourse().getTitle());
            }

            return info;

        } catch (Exception e) {
            log.warn("Subject not found for id: {} - {}", subjectId, e.getMessage());
            return null;
        }
    }
}