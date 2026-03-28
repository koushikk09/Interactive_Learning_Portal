package com.interactive_learning_portal.backend.coursemanagement.repository;

import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findBySubjectId(Long subjectId);

    List<Course> findByCourseTypeId(Long courseTypeId);
    List<Course> findByExamIdAndCourseTypeId(Long examId, Long courseTypeId);
    List<Course> findByTeacherId(Long teacherId);
    List<Course> findByExamId(Long examId);
}