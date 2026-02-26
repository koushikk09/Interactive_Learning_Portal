package com.interactive_learning_portal.backend.authnotes.entity;

import com.interactive_learning_portal.backend.authnotes.enums.OtpPurpose;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "otp_verifications")
@Data
public class OtpVerification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String identifier;

    @Column(name = "otp_code")
    private String otpCode;

    @Enumerated(EnumType.STRING)
    private OtpPurpose purpose;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
    private Boolean verified=false;

    @Column(name = "created_at")
    private LocalDateTime createdAt=LocalDateTime.now();
}
