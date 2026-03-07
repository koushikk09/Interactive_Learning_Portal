package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.interactive_learning_portal.backend.coursemanagement.dto.ExamRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.ExamResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.service.ExamService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exams")
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    @PostMapping
    public ExamResponseDTO createExam(@RequestBody ExamRequestDTO request) {
        return examService.createExam(request);
    }

    @GetMapping
    public List<ExamResponseDTO> getAllExams() {
        return examService.getAllExams();
    }

    @GetMapping("/{id}")
    public ExamResponseDTO getExamById(@PathVariable Long id) {
        return examService.getExamById(id);
    }
}