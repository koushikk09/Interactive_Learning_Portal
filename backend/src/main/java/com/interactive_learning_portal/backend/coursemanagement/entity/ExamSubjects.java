package com.interactive_learning_portal.backend.coursemanagement.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "exam_subject_mapping") // ✅ mapping table
@Data
public class ExamSubjects {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "exam_id")
    private Exam exam;

    @ManyToOne
    @JoinColumn(name = "subject_id") // 🔥 FK to subject table
    private Subject subject;
}
