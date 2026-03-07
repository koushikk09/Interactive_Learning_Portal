package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.CourseResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.CourseBundle;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseBundleRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ComboService {

    private final CourseBundleRepository bundleRepository;
    private final CourseRepository courseRepository;

    public ComboService(CourseBundleRepository bundleRepository,
                        CourseRepository courseRepository) {
        this.bundleRepository = bundleRepository;
        this.courseRepository = courseRepository;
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

    public List<CourseResponseDTO> getCoursesInCombo(Long comboId) {

        return bundleRepository.findByBundleCourseId(comboId)
                .stream()
                .map(b -> new CourseResponseDTO(
                        b.getIncludedCourse().getId(),
                        b.getIncludedCourse().getTitle()
                ))
                .collect(Collectors.toList());
    }
}