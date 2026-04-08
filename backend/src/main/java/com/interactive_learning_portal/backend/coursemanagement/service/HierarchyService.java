package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.HierarchyResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.SubjectResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.Course;
import com.interactive_learning_portal.backend.coursemanagement.entity.Exam;
import com.interactive_learning_portal.backend.coursemanagement.entity.ExamSubjects;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.repository.CourseRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.ExamRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.ExamSubjectRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class HierarchyService {

    private final ExamRepository examRepository;
    private final SubjectRepository subjectRepository;
    private final CourseRepository courseRepository;
    private final ExamSubjectRepository examSubjectRepository;

    public HierarchyService(
            ExamRepository examRepository,
            SubjectRepository subjectRepository,
            CourseRepository courseRepository,
            ExamSubjectRepository examSubjectRepository) {

        this.examRepository = examRepository;
        this.subjectRepository = subjectRepository;
        this.courseRepository = courseRepository;
        this.examSubjectRepository=examSubjectRepository;
    }

    public HierarchyResponseDTO getExamHierarchy(Long examId) {

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        List<Subject> subjects = examSubjectRepository.findByExamId(examId)
                .stream()
                .map(ExamSubjects::getSubject)
                .toList();

        List<SubjectResponseDTO> subjectDTOs = subjects.stream()
                .map(subject -> {

                    List<Course> courses =
                            courseRepository.findBySubjectId(subject.getId());

                    return new SubjectResponseDTO(
                            subject.getId(),
                            subject.getName(),
                            subject.getDescription(),
                            courses.size()
                    );
                })
                .collect(Collectors.toList());

        return new HierarchyResponseDTO(
                exam.getId(),
                exam.getName(),
                subjectDTOs
        );
    }
}