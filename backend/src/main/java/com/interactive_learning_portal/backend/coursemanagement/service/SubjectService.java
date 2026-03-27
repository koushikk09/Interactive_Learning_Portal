package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.*;
import com.interactive_learning_portal.backend.coursemanagement.entity.*;
import com.interactive_learning_portal.backend.coursemanagement.repository.*;
import com.interactive_learning_portal.backend.coursemanagement.dto.SubjectRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.SubjectResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.Exam;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.ExamRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final ExamRepository examRepository;
    private final CourseRepository courseRepository;

    public SubjectService(SubjectRepository subjectRepository,
                          ExamRepository examRepository,
                          CourseRepository courseRepository) {
        this.subjectRepository = subjectRepository;
        this.examRepository = examRepository;
        this.courseRepository = courseRepository;
    }

    public SubjectResponseDTO createSubject(Long examId, SubjectRequestDTO request) {

        Exam exam = examRepository.findById(examId).orElseThrow();

        Subject subject = new Subject();
        subject.setName(request.getName());
        subject.setDescription(request.getDescription());
        subject.setExam(exam);

        subjectRepository.save(subject);

        return new SubjectResponseDTO(
                subject.getId(),
                subject.getName(),
                subject.getDescription(),
                0
        );
    }
    public Subject getSubjectEntityById(Long subjectId) {
        return subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found with id: " + subjectId));
    }
    public List<SubjectResponseDTO> getSubjectsByExam(Long examId) {

        return subjectRepository.findByExamId(examId)
                .stream()
                .map(s -> new SubjectResponseDTO(
                        s.getId(),
                        s.getName(),
                        s.getDescription(),
                        courseRepository.findBySubjectId(s.getId()).size()
                ))
                .collect(Collectors.toList());
    }
    @Transactional
    public SubjectResponseDTO updateSubject(Long id, SubjectRequestDTO request) {

        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        subject.setName(request.getName());

        subject = subjectRepository.save(subject);

        return mapToDTO(subject);
    }
    @Transactional
    public void deleteSubject(Long id) {

        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        subjectRepository.delete(subject);
    }
    private SubjectResponseDTO mapToDTO(Subject subject) {
        return new SubjectResponseDTO(
                subject.getId(),
                subject.getName(),
                subject.getDescription(),
                0   // no course count available
        );
    }
}