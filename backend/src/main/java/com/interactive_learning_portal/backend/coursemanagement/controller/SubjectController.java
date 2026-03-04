package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.interactive_learning_portal.backend.coursemanagement.dto.SubjectRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.SubjectResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.service.SubjectService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subjects")
public class SubjectController {

    private final SubjectService service;

    public SubjectController(SubjectService service) {
        this.service = service;
    }

    @PostMapping
    public SubjectResponseDTO createSubject(@RequestBody SubjectRequestDTO dto) {
        return service.saveSubject(dto);
    }

    @GetMapping
    public List<SubjectResponseDTO> getAllSubjects() {
        return service.getAllSubjects();
    }

    @GetMapping("/{id}")
    public SubjectResponseDTO getSubjectById(@PathVariable Long id) {
        return service.getSubjectById(id);
    }

    @GetMapping("/unique")
    public List<String> getUniqueSubjects() {
        return service.getUniqueSubjects();
    }
}