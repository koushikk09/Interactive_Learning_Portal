package com.interactive_learning_portal.backend.coursemanagement.service;
import java.util.Objects;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.coursemanagement.dto.ComboCreateRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.ComboResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.CourseResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import com.interactive_learning_portal.backend.coursemanagement.entity.CourseBundle;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseBundleRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseTypeRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.ExamRepository;
import com.interactive_learning_portal.backend.authnotes.repository.TeacherRepository;
import com.interactive_learning_portal.backend.authnotes.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ComboService {

    private final CourseRepository courseRepository;
    private final CourseBundleRepository bundleRepository;
    private final ExamRepository examRepository;
    private final CourseTypeRepository courseTypeRepository;
    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;

    public ComboService(CourseRepository courseRepository,
                        CourseBundleRepository bundleRepository,
                        ExamRepository examRepository,
                        CourseTypeRepository courseTypeRepository,
                        TeacherRepository teacherRepository,UserRepository userRepository) {
        this.courseRepository = courseRepository;
        this.bundleRepository = bundleRepository;
        this.examRepository = examRepository;
        this.courseTypeRepository = courseTypeRepository;
        this.teacherRepository = teacherRepository;
        this.userRepository=userRepository;
    }

    // ✅ CREATE COMBO
    @Transactional
    public Long createCombo(ComboCreateRequestDTO request) {

        Course combo = new Course();

        combo.setTitle(request.getTitle());
        combo.setDescription(request.getDescription());
        combo.setThumbnailUrl(request.getThumbnailUrl());
        combo.setPrice(request.getPrice());
        combo.setValidityDays(request.getValidityDays());

        combo.setExam(examRepository.findById(request.getExamId()).orElseThrow());
        combo.setCourseType(courseTypeRepository.findById(request.getCourseTypeId()).orElseThrow());
        combo.setTeacher(teacherRepository.findById(request.getTeacherId()).orElseThrow());

// ✅ ADD THIS
        Long userId = getCurrentUserId();
        User user = userRepository.findById(userId).orElseThrow();
        combo.setCreatedBy(user);

        courseRepository.save(combo);

        for (Long courseId : request.getIncludedCourseIds()) {

            CourseBundle bundle = new CourseBundle();
            bundle.setBundleCourse(combo);
            bundle.setIncludedCourse(courseRepository.findById(courseId).orElseThrow());

            bundleRepository.save(bundle);
        }

        return combo.getId();
    }

    // ✅ ADD COURSE TO COMBO
    public void addCourseToCombo(Long comboId, Long courseId) {

        Course combo = courseRepository.findById(comboId).orElseThrow();
        Course course = courseRepository.findById(courseId).orElseThrow();

        CourseBundle bundle = new CourseBundle();
        bundle.setBundleCourse(combo);
        bundle.setIncludedCourse(course);

        bundleRepository.save(bundle);
    }

    // ✅ GET COURSES IN COMBO
    public List<CourseResponseDTO> getCoursesInCombo(Long comboId) {

        List<CourseBundle> bundles =
                bundleRepository.findByBundleCourseIdWithCourse(comboId);

        return bundles.stream()
                .map(bundle -> {
                    Course c = bundle.getIncludedCourse();

                    CourseResponseDTO dto = new CourseResponseDTO();
                    dto.setId(c.getId());
                    dto.setTitle(c.getTitle());
                    dto.setDescription(c.getDescription());
                    dto.setPrice(c.getPrice());
                    dto.setValidityDays(c.getValidityDays());

                    // ✅ Subject ID
                    if (c.getSubject() != null) {
                        dto.setSubjectId(c.getSubject().getId());
                    }

                    return dto;
                })
                .toList();
    }

    // ✅ GET SINGLE COMBO
    public ComboResponseDTO getComboById(Long comboId) {

        Course combo = courseRepository.findById(comboId).orElseThrow();
        return mapToDTO(combo);
    }

    // ✅ GET ALL COMBOS
    public List<ComboResponseDTO> getAllCombos() {

        Long COMBO_TYPE_ID = 4L;

        return courseRepository
                .findByCourseTypeIdAndIsDeletedFalse(COMBO_TYPE_ID)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    // ✅ UPDATE COMBO
    @Transactional
    public ComboResponseDTO updateCombo(Long comboId, ComboCreateRequestDTO request) {

        Course combo = courseRepository.findById(comboId).orElseThrow();

        combo.setTitle(request.getTitle());
        combo.setDescription(request.getDescription());
        combo.setThumbnailUrl(request.getThumbnailUrl());
        combo.setPrice(request.getPrice());
        combo.setValidityDays(request.getValidityDays());

        combo.setExam(examRepository.findById(request.getExamId()).orElseThrow());
        combo.setCourseType(courseTypeRepository.findById(request.getCourseTypeId()).orElseThrow());
        combo.setTeacher(teacherRepository.findById(request.getTeacherId()).orElseThrow());

        // delete old mappings
        bundleRepository.deleteByBundleCourse(combo);

        // add new mappings
        for (Long courseId : request.getIncludedCourseIds()) {
            CourseBundle bundle = new CourseBundle();
            bundle.setBundleCourse(combo);
            bundle.setIncludedCourse(courseRepository.findById(courseId).orElseThrow());
            bundleRepository.save(bundle);
        }

        return mapToDTO(combo);
    }

    // ✅ DELETE COMBO
    @Transactional
    public void deleteCombo(Long comboId) {

        Course combo = courseRepository.findById(comboId).orElseThrow();

        bundleRepository.deleteByBundleCourse(combo);
        courseRepository.delete(combo);
    }

    // ✅ MAPPER METHOD
    private ComboResponseDTO mapToDTO(Course combo) {

        ComboResponseDTO dto = new ComboResponseDTO();

        dto.setId(combo.getId());
        dto.setTitle(combo.getTitle());
        dto.setDescription(combo.getDescription());
        dto.setThumbnailUrl(combo.getThumbnailUrl());
        dto.setPrice(combo.getPrice());
        dto.setValidityDays(combo.getValidityDays());

        dto.setExamName(
                combo.getExam() != null ? combo.getExam().getName() : null
        );

        dto.setCourseTypeName(
                combo.getCourseType() != null ? combo.getCourseType().getName() : null
        );

        dto.setTeacherName(
                combo.getTeacher() != null &&
                        combo.getTeacher().getUser() != null
                        ? combo.getTeacher().getUser().getFullName()
                        : null
        );

        List<String> includedCourses =
                bundleRepository.findByBundleCourse(combo)
                        .stream()
                        .map(b -> b.getIncludedCourse() != null
                                ? b.getIncludedCourse().getTitle()
                                : null)
                        .filter(Objects::nonNull)
                        .toList();

        dto.setIncludedCourses(includedCourses);

        return dto;
    }
    /*private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            throw new RuntimeException("User not authenticated");
        }

        return Long.parseLong(auth.getName());
    }*/
    private Long getCurrentUserId() {
        return 1L; // hardcoded user id
    }

}