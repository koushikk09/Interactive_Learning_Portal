package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.*;
import com.interactive_learning_portal.backend.coursemanagement.dto.ExamRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.ExamResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.Exam;
import com.interactive_learning_portal.backend.coursemanagement.repository.ExamRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExamService {

    private final ExamRepository examRepository;

    public ExamService(ExamRepository examRepository) {
        this.examRepository = examRepository;
    }

    public ExamResponseDTO createExam(ExamRequestDTO request) {

        Exam exam = new Exam();
        exam.setName(request.getName());

        examRepository.save(exam);

        return new ExamResponseDTO(exam.getId(), exam.getName());
    }

    public List<ExamResponseDTO> getAllExams() {

        return examRepository.findAll()
                .stream()
                .map(e -> new ExamResponseDTO(e.getId(), e.getName()))
                .collect(Collectors.toList());
    }

    public ExamResponseDTO getExamById(Long id) {

        Exam exam = examRepository.findById(id).orElseThrow();

        return new ExamResponseDTO(exam.getId(), exam.getName());
    }
}