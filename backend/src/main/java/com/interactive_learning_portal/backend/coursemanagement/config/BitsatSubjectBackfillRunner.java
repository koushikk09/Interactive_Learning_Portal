package com.interactive_learning_portal.backend.coursemanagement.config;

import com.interactive_learning_portal.backend.coursemanagement.entity.Exam;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.repository.ExamRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.SubjectRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class BitsatSubjectBackfillRunner implements CommandLineRunner {

    private final ExamRepository examRepository;
    private final SubjectRepository subjectRepository;

    public BitsatSubjectBackfillRunner(ExamRepository examRepository,
                                       SubjectRepository subjectRepository) {
        this.examRepository = examRepository;
        this.subjectRepository = subjectRepository;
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
        for (Subject subject : subjectRepository.findByExamId(exam.getId())) {
            if (subject.getName() != null) {
                existing.add(normalize(subject.getName()));
            }
        }

        for (BitsatSubject seed : BITSAT_SUBJECTS) {
            if (existing.contains(normalize(seed.name()))) {
                continue;
            }
            Subject subject = new Subject();
            subject.setName(seed.name());
            subject.setDescription(seed.description());
            subject.setExam(exam);
            subjectRepository.save(subject);
        }
    }

    private boolean isBitsatExam(String examName) {
        String normalized = normalize(examName);
        return normalized.contains("BITSAT") || normalized.contains("BITSADMISSIONTEST");
    }

    private String normalize(String value) {
        return value == null ? "" : value.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
    }

    private record BitsatSubject(String name, String description) {
    }

    private static final List<BitsatSubject> BITSAT_SUBJECTS = List.of(
            new BitsatSubject("Physics", "BITSAT Physics"),
            new BitsatSubject("Chemistry", "BITSAT Chemistry"),
            new BitsatSubject("Mathematics", "BITSAT Mathematics"),
            new BitsatSubject("English & LR", "BITSAT English & Logical Reasoning")
    );
}
