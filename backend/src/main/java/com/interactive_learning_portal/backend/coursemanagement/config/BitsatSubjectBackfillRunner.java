package com.interactive_learning_portal.backend.coursemanagement.config;

import com.interactive_learning_portal.backend.coursemanagement.entity.Exam;
import com.interactive_learning_portal.backend.coursemanagement.entity.ExamSubjects;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.repository.ExamRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.ExamSubjectRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

//@Component
public class BitsatSubjectBackfillRunner implements CommandLineRunner {

    private final ExamRepository examRepository;
    private final ExamSubjectRepository examSubjectRepository;
    private final SubjectRepository subjectRepository;

    public BitsatSubjectBackfillRunner(ExamRepository examRepository,
                                       SubjectRepository subjectRepository,
                                       ExamSubjectRepository examSubjectRepository) {
        this.examRepository = examRepository;
        this.subjectRepository = subjectRepository;
        this.examSubjectRepository = examSubjectRepository;
    }

    @Override
    public void run(String... args) {
        List<Exam> exams = examRepository.findAll();

        for (Exam exam : exams) {
            if (!isBitsatExam(exam.getName())) {
                continue;
            }
            ensureSubjects(exam);
        }
    }

    private void ensureSubjects(Exam exam) {

        Set<String> existing = new HashSet<>();

        // ✅ FIX: use ExamSubjectRepository instead of SubjectRepository
        List<Subject> subjects = examSubjectRepository.findByExamId(exam.getId())
                .stream()
                .map(ExamSubjects::getSubject)
                .toList();

        for (Subject subject : subjects) {
            if (subject.getName() != null) {
                existing.add(normalize(subject.getName()));
            }
        }

        for (BitsatSubject seed : BITSAT_SUBJECTS) {

            if (existing.contains(normalize(seed.name()))) {
                continue;
            }

            // ✅ create subject
            Subject subject = new Subject();
            subject.setName(seed.name());
            subject.setDescription(seed.description());

            subjectRepository.save(subject);

            // ✅ create mapping
            ExamSubjects mapping = new ExamSubjects();
            mapping.setExam(exam);
            mapping.setSubject(subject);

            examSubjectRepository.save(mapping);
        }
    }

    private boolean isBitsatExam(String examName) {
        String normalized = normalize(examName);
        return normalized.contains("BITSAT") ||
                normalized.contains("BITSADMISSIONTEST");
    }

    private String normalize(String value) {
        return value == null ? "" :
                value.replaceAll("[^A-Za-z0-9]", "")
                        .toUpperCase(Locale.ROOT);
    }

    private record BitsatSubject(String name, String description) {}

    private static final List<BitsatSubject> BITSAT_SUBJECTS = List.of(
            new BitsatSubject("Physics", "BITSAT Physics"),
            new BitsatSubject("Chemistry", "BITSAT Chemistry"),
            new BitsatSubject("Mathematics", "BITSAT Mathematics"),
            new BitsatSubject("English & LR", "BITSAT English & Logical Reasoning")
    );
}