package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.interactive_learning_portal.backend.coursemanagement.dto.ComboRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.ComboCreateRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.CourseResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.service.ComboService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/combos")
public class ComboController {

    private final ComboService comboService;

    public ComboController(ComboService comboService) {
        this.comboService = comboService;
    }
    @PostMapping
    public Long createCombo(@RequestBody ComboCreateRequestDTO request) {
        return comboService.createCombo(request);
    }
    @PostMapping("/{comboId}/courses")
    public void addCourseToCombo(
            @PathVariable Long comboId,
            @RequestBody ComboRequestDTO request) {

        comboService.addCourseToCombo(comboId, request.getIncludedCourseId());
    }

    @GetMapping("/{comboId}/courses")
    public List<CourseResponseDTO> getCoursesInCombo(@PathVariable Long comboId) {
        return comboService.getCoursesInCombo(comboId);
    }
}