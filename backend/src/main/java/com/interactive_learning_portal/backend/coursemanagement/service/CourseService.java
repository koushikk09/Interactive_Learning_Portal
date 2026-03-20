package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.CourseRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.CourseResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import com.interactive_learning_portal.backend.coursemanagement.entity.Exam;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.entity.CourseType;
import com.interactive_learning_portal.backend.authnotes.repository.UserRepository;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.authnotes.entity.Teacher;
import com.interactive_learning_portal.backend.authnotes.repository.TeacherRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseTypeRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.ExamRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;
    private final ExamRepository examRepository;
    private final CourseTypeRepository courseTypeRepository;
    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;

    public CourseService(CourseRepository courseRepository,
                         SubjectRepository subjectRepository,
                         ExamRepository examRepository,
                         CourseTypeRepository courseTypeRepository,
                         UserRepository userRepository,TeacherRepository teacherRepository) {

        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
        this.examRepository = examRepository;
        this.courseTypeRepository = courseTypeRepository;
        this.userRepository=userRepository;
        this.teacherRepository=teacherRepository;
    }

    public CourseResponseDTO createCourse(CourseRequestDTO request) {

        Course course = new Course();

        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setThumbnailUrl(request.getThumbnailUrl());
        course.setPrice(request.getPrice());
        course.setValidityDays(request.getValidityDays());

        Exam exam = examRepository.findById(request.getExamId())
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        CourseType courseType = courseTypeRepository.findById(request.getCourseTypeId())
                .orElseThrow(() -> new RuntimeException("CourseType not found"));

        course.setExam(exam);
        course.setSubject(subject);
        course.setCourseType(courseType);

        User user = userRepository.findById(1L)
                .orElseThrow(() -> new RuntimeException("User not found"));

        course.setCreatedBy(user);

        course.setCreatedAt(LocalDateTime.now());
        course.setUpdatedAt(LocalDateTime.now());
        course.setIsActive(true);
        course.setEnrollmentCount(0);
        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        course.setTeacher(teacher);

        return mapToResponse(courseRepository.save(course));
    }

    public CourseResponseDTO updateCourse(Long id, CourseRequestDTO request) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (request.getTitle() != null) {
            course.setTitle(request.getTitle());
        }

        if (request.getPrice() != null) {
            course.setPrice(request.getPrice());
        }

        if (request.getValidityDays() != null) {
            course.setValidityDays(request.getValidityDays());
        }

        course.setUpdatedAt(java.time.LocalDateTime.now());

        Course updatedCourse = courseRepository.save(course);

        return mapToResponse(updatedCourse);
    }

    private CourseResponseDTO mapToResponse(Course course) {

        CourseResponseDTO dto = new CourseResponseDTO();

        dto.setId(course.getId());
        dto.setTitle(course.getTitle());
        dto.setDescription(course.getDescription());
        dto.setThumbnailUrl(course.getThumbnailUrl());
        dto.setPrice(course.getPrice());
        dto.setValidityDays(course.getValidityDays());

        dto.setExamId(course.getExam().getId());
        dto.setSubjectId(course.getSubject().getId());
        dto.setCourseTypeId(course.getCourseType().getId());

        dto.setCreatedBy(course.getCreatedBy().getId());

        dto.setIsActive(course.getIsActive());
        dto.setEnrollmentCount(course.getEnrollmentCount());
        dto.setTeacherId(course.getTeacher().getId());
        return dto;
    }

    public List<CourseResponseDTO> getCoursesBySubject(Long subjectId) {

        return courseRepository.findBySubjectId(subjectId)
                .stream()
                .map(c -> new CourseResponseDTO(c.getId(), c.getTitle()))
                .collect(Collectors.toList());
    }

    public List<CourseResponseDTO> getCoursesByType(Long typeId) {

        return courseRepository.findByCourseTypeId(typeId)
                .stream()
                .map(c -> new CourseResponseDTO(c.getId(), c.getTitle()))
                .collect(Collectors.toList());
    }



    

    public List<Course> getCoursesByExamAndCourseType(Long examId, Long courseTypeId) {
        return courseRepository.findByExamIdAndCourseTypeId(examId, courseTypeId);
    }
    public void deleteCourse(Long id) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        course.setIsActive(false);
        course.setUpdatedAt(java.time.LocalDateTime.now());

        courseRepository.save(course);
    }
}