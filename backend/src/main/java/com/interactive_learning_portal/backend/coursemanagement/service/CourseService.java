package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.CourseRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.CourseResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseTypeRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.ExamRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;
    private final ExamRepository examRepository;
    private final CourseTypeRepository courseTypeRepository;

    public CourseService(CourseRepository courseRepository,
                         SubjectRepository subjectRepository,
                         ExamRepository examRepository,
                         CourseTypeRepository courseTypeRepository) {

        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
        this.examRepository = examRepository;
        this.courseTypeRepository = courseTypeRepository;
    }

    public CourseResponseDTO createCourse(CourseRequestDTO request) {

        Course course = new Course();

        course.setTitle(request.getTitle());

        course.setExam(
                examRepository.findById(request.getExamId()).orElseThrow()
        );

        course.setSubject(
                subjectRepository.findById(request.getSubjectId()).orElseThrow()
        );

        course.setCourseType(
                courseTypeRepository.findById(request.getCourseTypeId()).orElseThrow()
        );

        courseRepository.save(course);

        return new CourseResponseDTO(
                course.getId(),
                course.getTitle()
        );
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
}