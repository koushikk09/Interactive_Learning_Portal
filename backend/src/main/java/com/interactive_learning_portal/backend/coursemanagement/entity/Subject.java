package com.interactive_learning_portal.backend.coursemanagement.entity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import com.interactive_learning_portal.backend.authnotes.entity.Teacher;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "subject")
@Data
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="subject_id")
    private Long id;

    @Column(name = "subject_name")
    private String name;
    private String description;

    @ManyToMany(mappedBy = "subjects")
    private Set<Teacher> teachers;
}
