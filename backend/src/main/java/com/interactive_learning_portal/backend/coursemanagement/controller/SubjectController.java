package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.interactive_learning_portal.backend.coursemanagement.dto.SubjectRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.SubjectResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.service.SubjectService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exams/{examId}/subjects")
public class SubjectController {

    private final SubjectService subjectService;

    public SubjectController(SubjectService subjectService) {
        this.subjectService = subjectService;
    }

    @PostMapping
    public SubjectResponseDTO createSubject(
            @PathVariable Long examId,
            @RequestBody SubjectRequestDTO request) {

        return subjectService.createSubject(examId, request);
    }

    @GetMapping
    public List<SubjectResponseDTO> getSubjectsByExam(@PathVariable Long examId) {
        return subjectService.getSubjectsByExam(examId);
    }
    @PutMapping("/{id}")
    public SubjectResponseDTO updateSubject(
            @PathVariable Long id,
            @RequestBody SubjectRequestDTO request) {

        return subjectService.updateSubject(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteSubject(@PathVariable Long id) {
        subjectService.deleteSubject(id);
    }
}