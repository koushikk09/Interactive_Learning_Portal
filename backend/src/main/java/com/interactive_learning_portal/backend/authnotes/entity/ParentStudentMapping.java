package com.interactive_learning_portal.backend.authnotes.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "parent_student_mapping")
@Data
public class ParentStudentMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "parent_id")
    private Long parentId;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
