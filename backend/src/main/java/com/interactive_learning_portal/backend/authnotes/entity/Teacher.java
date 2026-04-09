package com.interactive_learning_portal.backend.authnotes.entity;

import com.interactive_learning_portal.backend.authnotes.enums.VerificationStatus;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;
import java.util.Set;

@Entity
@Table(name = "teachers")
@Data
public class Teacher {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name="user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name="verified_by")
    private Admin verifiedBy;

    @Enumerated(EnumType.STRING)
    private VerificationStatus verificationStatus;

    private String qualification;


    private Integer experienceYears;

    @Column(columnDefinition="TEXT")
    private String bio;

    @ManyToMany(fetch=FetchType.EAGER)
    @JoinTable(
            name = "teacher_subjects",
            joinColumns = @JoinColumn(name = "teacher_id"),
            inverseJoinColumns = @JoinColumn(name = "subject_id")
    )
    private List<Subject> subjects;

}
