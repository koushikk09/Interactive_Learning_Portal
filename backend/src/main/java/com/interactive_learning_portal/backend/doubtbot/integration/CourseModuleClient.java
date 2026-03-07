package com.interactive_learning_portal.backend.doubtbot.integration;

import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;
import com.interactive_learning_portal.backend.coursemanagement.service.SubjectService;
import com.interactive_learning_portal.backend.doubtbot.dto.SubjectInfoDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Bridge between doubtbot and course-management modules
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CourseModuleClient {

    private final SubjectService subjectService;
    private final CourseRepository courseRepository;

    public SubjectInfoDTO getSubjectById(Long subjectId) {

        try {

            log.debug("Fetching subject info for id: {}", subjectId);

            Subject subject = subjectService.getSubjectEntityById(subjectId);

            if (subject == null) {
                return null;
            }

            SubjectInfoDTO dto = new SubjectInfoDTO();

            dto.setId(subject.getId());
            dto.setName(subject.getName());
            dto.setDescription(subject.getDescription());

            // Fetch course for this subject
            List<Course> courses = courseRepository.findBySubjectId(subjectId);

            if (!courses.isEmpty()) {
                Course course = courses.get(0); // take first course
                dto.setCourseId(course.getId());
                dto.setCourseName(course.getTitle());
            }

            return dto;

        } catch (Exception e) {
            log.warn("Subject not found for id {} : {}", subjectId, e.getMessage());
            return null;
        }
    }
}
