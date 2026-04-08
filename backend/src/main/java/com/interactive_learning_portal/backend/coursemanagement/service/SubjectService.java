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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final ExamRepository examRepository;
    private final CourseRepository courseRepository;
    @Autowired
    private ExamSubjectRepository examSubjectRepository;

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

        subjectRepository.save(subject);

// mapping
        ExamSubjects examSubject = new ExamSubjects();
        examSubject.setExam(exam);
        examSubject.setSubject(subject);

        examSubjectRepository.save(examSubject);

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
        List<Subject> subjects = examSubjectRepository.findByExamId(examId)
                .stream()
                .map(ExamSubjects::getSubject)
                .toList();
        Exam exam = examRepository.findById(examId).orElse(null);
        Map<Long, Long> courseCountsBySubject = courseRepository.findByExamId(examId).stream()
                .filter(course -> course.getSubject() != null && course.getSubject().getId() != null)
                .collect(Collectors.groupingBy(
                        course -> course.getSubject().getId(),
                        Collectors.counting()
                ));

        if (exam != null && isBitsatExam(exam.getName()) && hasCombinedBitsatSubject(subjects)) {
            List<String> preferredOrder = List.of("Mathematics", "Physics", "Chemistry", "English & LR");
            List<SubjectResponseDTO> ordered = new ArrayList<>();
            for (String subjectName : preferredOrder) {
                subjects.stream()
                        .filter(subject -> subject.getName() != null && normalize(subject.getName()).equals(normalize(subjectName)))
                        .findFirst()
                        .ifPresent(subject -> ordered.add(new SubjectResponseDTO(
                                subject.getId(),
                                subject.getName(),
                                subject.getDescription(),
                                courseCountsBySubject.getOrDefault(subject.getId(), 0L).intValue()
                        )));
            }
            return ordered;
        }

        return subjects.stream()
                .map(s -> new SubjectResponseDTO(
                        s.getId(),
                        s.getName(),
                        s.getDescription(),
                        courseCountsBySubject.getOrDefault(s.getId(), 0L).intValue()
                ))
                .collect(Collectors.toList());
    }

    private boolean isBitsatExam(String examName) {
        String normalized = normalize(examName);
        return normalized.contains("BITSAT") || normalized.contains("BITSADMISSIONTEST");
    }

    private boolean hasCombinedBitsatSubject(List<Subject> subjects) {
        return subjects.stream()
                .map(Subject::getName)
                .filter(name -> name != null)
                .map(this::normalize)
                .anyMatch(name -> name.equals(normalize("English & LR")));
    }

    private String normalize(String value) {
        return value == null ? "" : value.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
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
