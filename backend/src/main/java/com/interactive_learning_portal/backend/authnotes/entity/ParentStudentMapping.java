package com.interactive_learning_portal.backend.authnotes.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "parent_student_mapping")
@Data
public class ParentStudentMapping {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "parent_id")
    private Parent parent;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private Student student;
}
