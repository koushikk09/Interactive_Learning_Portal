package com.interactive_learning_portal.backend.authnotes.entity;

import com.interactive_learning_portal.backend.authnotes.enums.VerificationStatus;
import jakarta.persistence.*;
import lombok.Data;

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

    @Column(columnDefinition="TEXT")
    private String specialization;

    private Integer experienceYears;

    @Column(columnDefinition="TEXT")
    private String bio;
}
