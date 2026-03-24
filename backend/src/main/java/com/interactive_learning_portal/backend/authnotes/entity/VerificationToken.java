package com.interactive_learning_portal.backend.authnotes.entity;

import com.interactive_learning_portal.backend.authnotes.enums.VerificationPurpose;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "verification_tokens")
@Data
public class VerificationToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(length = 255, unique = true)
    private String token;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose")
    private VerificationPurpose purpose;

    private LocalDateTime expiresAt;

    private boolean verified;

    private LocalDateTime createdAt = LocalDateTime.now();
}