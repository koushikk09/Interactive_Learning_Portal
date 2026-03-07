package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.interactive_learning_portal.backend.coursemanagement.dto.CourseTypeRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.CourseTypeResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.service.CourseTypeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/course-types")
public class CourseTypeController {

    private final CourseTypeService courseTypeService;

    public CourseTypeController(CourseTypeService courseTypeService) {
        this.courseTypeService = courseTypeService;
    }

    @PostMapping
    public CourseTypeResponseDTO createCourseType(
            @RequestBody CourseTypeRequestDTO request) {

        return courseTypeService.createCourseType(request);
    }

    @GetMapping
    public List<CourseTypeResponseDTO> getAllCourseTypes() {
        return courseTypeService.getAllCourseTypes();
    }
}