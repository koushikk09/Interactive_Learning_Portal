package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.CourseResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.ComboCreateRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.CourseBundle;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseBundleRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.ExamRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseTypeRepository;
import com.interactive_learning_portal.backend.authnotes.repository.TeacherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ComboService {

    private final CourseBundleRepository bundleRepository;
    private final CourseRepository courseRepository;
    private final ExamRepository examRepository;
    private final TeacherRepository teacherRepository;
    private final CourseTypeRepository courseTypeRepository;

    public ComboService(CourseBundleRepository bundleRepository,
                        CourseRepository courseRepository,ExamRepository examRepository,
                        TeacherRepository teacherRepository,CourseTypeRepository
                        courseTypeRepository) {
        this.bundleRepository = bundleRepository;
        this.courseRepository = courseRepository;
        this.examRepository=examRepository;
        this.teacherRepository=teacherRepository;
        this.courseTypeRepository=courseTypeRepository;
    }

    public void addCourseToCombo(Long comboId, Long includedCourseId) {

        CourseBundle bundle = new CourseBundle();

        bundle.setBundleCourse(
                courseRepository.findById(comboId).orElseThrow()
        );

        bundle.setIncludedCourse(
                courseRepository.findById(includedCourseId).orElseThrow()
        );

        bundleRepository.save(bundle);
    }
    @Transactional(readOnly = true)
    public List<CourseResponseDTO> getCoursesInCombo(Long comboId) {

        return bundleRepository.findByBundleCourseIdWithCourse(comboId)
                .stream()
                .map(b -> {
                    var c = b.getIncludedCourse();

                    CourseResponseDTO dto = new CourseResponseDTO();
                    dto.setId(c.getId());
                    dto.setTitle(c.getTitle());
                    dto.setDescription(c.getDescription());
                    dto.setThumbnailUrl(c.getThumbnailUrl());
                    dto.setPrice(c.getPrice());
                    dto.setValidityDays(c.getValidityDays());

                    // Assuming these are entities → getId()
                    if (c.getExam() != null)
                        dto.setExamId(c.getExam().getId());

                    if (c.getSubject() != null)
                        dto.setSubjectId(c.getSubject().getId());

                    if (c.getCourseType() != null)
                        dto.setCourseTypeId(c.getCourseType().getId());

                    if (c.getTeacher() != null)
                        dto.setTeacherId(c.getTeacher().getId());

                    dto.setIsActive(c.getIsActive());
                    dto.setEnrollmentCount(c.getEnrollmentCount());

                    return dto;
                })
                .toList();
    }
    @Transactional
    public Long createCombo(ComboCreateRequestDTO request) {

        Course combo = new Course();
        combo.setTitle(request.getTitle());
        combo.setDescription(request.getDescription());
        combo.setThumbnailUrl(request.getThumbnailUrl());
        combo.setPrice(request.getPrice());
        combo.setValidityDays(request.getValidityDays());

        combo.setSubject(null); // 🚨 IMPORTANT → marks as combo

        combo.setExam(
                examRepository.findById(request.getExamId()).orElseThrow()
        );

        combo.setCourseType(
                courseTypeRepository.findById(request.getCourseTypeId()).orElseThrow()
        );

        combo.setTeacher(
                teacherRepository.findById(request.getTeacherId()).orElseThrow()
        );

        courseRepository.save(combo);

        for (Long courseId : request.getIncludedCourseIds()) {

            CourseBundle bundle = new CourseBundle();

            bundle.setBundleCourse(combo);

            bundle.setIncludedCourse(
                    courseRepository.findById(courseId).orElseThrow()
            );

            bundleRepository.save(bundle);
        }

        return combo.getId();
    }

}