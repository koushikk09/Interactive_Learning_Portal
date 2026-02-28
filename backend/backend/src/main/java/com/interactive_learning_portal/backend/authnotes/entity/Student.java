package com.interactive_learning_portal.backend.authnotes.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "students")
@Data
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;   // ✅ REQUIRED PRIMARY KEY

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String parentName;
    private String parentEmail;

    private LocalDate dateOfBirth;
    private String gradeLevel;

}
