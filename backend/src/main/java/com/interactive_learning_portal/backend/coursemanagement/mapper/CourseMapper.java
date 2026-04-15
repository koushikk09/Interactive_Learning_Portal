package com.interactive_learning_portal.backend.coursemanagement.mapper;

import com.interactive_learning_portal.backend.coursemanagement.dto.CourseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import org.springframework.stereotype.Component;

@Component
public class CourseMapper {
    public CourseDTO toDTO(Course course) {
        CourseDTO dto = new CourseDTO();
        dto.setId(course.getId());
        dto.setTitle(course.getTitle());
        dto.setDescription(course.getDescription());
        dto.setThumbnailUrl(course.getThumbnailUrl());
        dto.setPrice(course.getPrice());
        dto.setValidityDays(course.getValidityDays());
        dto.setIsActive(course.getIsActive());
        dto.setEnrollmentCount(course.getEnrollmentCount());

        if (course.getExam() != null)
            dto.setExamName(course.getExam().getName());

        if (course.getSubject() != null)
            dto.setSubjectName(course.getSubject().getName());

        if (course.getCourseType() != null)
            dto.setCourseTypeName(course.getCourseType().getName());

        if (course.getTeacher() != null && course.getTeacher().getUser() != null)
            dto.setTeacherName(course.getTeacher().getUser().getFullName());

        return dto;
    }
}
