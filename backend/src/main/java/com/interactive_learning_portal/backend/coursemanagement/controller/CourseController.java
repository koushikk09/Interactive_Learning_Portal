package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.interactive_learning_portal.backend.authnotes.dto.TeacherDTO;
import com.interactive_learning_portal.backend.authnotes.service.TeacherService;
import com.interactive_learning_portal.backend.coursemanagement.dto.CourseRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.CourseResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.service.CourseService;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;
    private final TeacherService teacherService;

    public CourseController(CourseService courseService,
                            TeacherService teacherService) {
        this.courseService = courseService;
        this.teacherService = teacherService;
    }

    @PostMapping
    public CourseResponseDTO createCourse(@RequestBody CourseRequestDTO request) {
        return courseService.createCourse(request);
    }

    @PutMapping("/{id}")
    public CourseResponseDTO updateCourse(
            @PathVariable Long id,
            @RequestBody CourseRequestDTO request) {

        return courseService.updateCourse(id, request);
    }

    // ================= NEW API =================
    @GetMapping("/subject/{subjectId}/teachers")
    public List<TeacherDTO> getTeachersBySubject(
            @PathVariable Long subjectId) {

        return teacherService.getTeachersBySubjectId(subjectId);
    }

    @GetMapping("/subjects/{subjectId}")
    public List<CourseResponseDTO> getCoursesBySubject(@PathVariable Long subjectId) {
        return courseService.getCoursesBySubject(subjectId);
    }

    @GetMapping("/course-types/{typeId}")
    public List<CourseResponseDTO> getCoursesByType(@PathVariable Long typeId) {
        return courseService.getCoursesByType(typeId);
    }

    @GetMapping("/exams/{examId}/course-types/{courseTypeId}")
    public ResponseEntity<List<CourseResponseDTO>> getCoursesByExamAndCourseType(
            @PathVariable Long examId,
            @PathVariable Long courseTypeId) {
        return ResponseEntity.ok(courseService.getCoursesByExamAndCourseType(examId, courseTypeId));
    }

    @DeleteMapping("/{id}")
    public String deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return "Course deleted successfully";
    }

    @GetMapping("/teacher/{teacherId}")
    public List<CourseResponseDTO> getCoursesByTeacher(
            @PathVariable Long teacherId) {

        return courseService.getCoursesByTeacher(teacherId);
    }

    @GetMapping("/exam/{examId}")
    public List<CourseResponseDTO> getCoursesByExam(@PathVariable Long examId) {
        return courseService.getCoursesByExam(examId);
    }

    @GetMapping("/my-courses/{studentId}")
    public List<CourseResponseDTO> getMyCourses(@PathVariable Long studentId) {
        return courseService.getMyCourses(studentId);
    }
}