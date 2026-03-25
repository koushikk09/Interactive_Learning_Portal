package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.interactive_learning_portal.backend.coursemanagement.dto.ComboCreateRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.ComboRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.ComboResponseDTO;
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

    // ✅ CREATE COMBO
    @PostMapping
    public Long createCombo(@RequestBody ComboCreateRequestDTO request) {
        return comboService.createCombo(request);
    }

    // ✅ ADD COURSE TO COMBO
    @PostMapping("/{comboId}/courses")
    public void addCourseToCombo(
            @PathVariable Long comboId,
            @RequestBody ComboRequestDTO request) {

        comboService.addCourseToCombo(comboId, request.getIncludedCourseId());
    }

    // ✅ GET COURSES IN COMBO
    @GetMapping("/{comboId}/courses")
    public List<CourseResponseDTO> getCoursesInCombo(@PathVariable Long comboId) {
        return comboService.getCoursesInCombo(comboId);
    }

    // ✅ GET SINGLE COMBO
    @GetMapping("/{comboId}")
    public ComboResponseDTO getCombo(@PathVariable Long comboId) {
        return comboService.getComboById(comboId);
    }

    // ✅ GET ALL COMBOS
    @GetMapping
    public List<ComboResponseDTO> getAllCombos() {
        return comboService.getAllCombos();
    }

    // ✅ UPDATE COMBO
    @PutMapping("/{comboId}")
    public ComboResponseDTO updateCombo(
            @PathVariable Long comboId,
            @RequestBody ComboCreateRequestDTO request) {

        return comboService.updateCombo(comboId, request);
    }

    // ✅ DELETE COMBO
    @DeleteMapping("/{comboId}")
    public void deleteCombo(@PathVariable Long comboId) {
        comboService.deleteCombo(comboId);
    }
}