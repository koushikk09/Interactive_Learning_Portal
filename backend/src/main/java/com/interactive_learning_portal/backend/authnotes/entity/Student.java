package com.interactive_learning_portal.backend.authnotes.entity;

import com.interactive_learning_portal.backend.coursemanagement.entity.Enrollment;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "students")
@Data
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String parentName;
    private String parentEmail;

    private LocalDate dateOfBirth;
    private String gradeLevel;

    @OneToMany(mappedBy = "student")
    private List<Enrollment> enrollments;

}
