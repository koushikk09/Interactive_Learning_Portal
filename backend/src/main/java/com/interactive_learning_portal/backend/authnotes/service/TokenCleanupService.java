package com.interactive_learning_portal.backend.authnotes.service;

import com.interactive_learning_portal.backend.authnotes.repository.VerificationTokenRepository;
import com.interactive_learning_portal.backend.authnotes.repository.PasswordResetTokenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TokenCleanupService {

    private final VerificationTokenRepository verificationTokenRepo;
    private final PasswordResetTokenRepository resetTokenRepo;

    // runs every 30 minutes
    @Transactional
    @Scheduled(fixedRate = 1800000)
    public void cleanupExpiredTokens() {

        LocalDateTime now = LocalDateTime.now();

        verificationTokenRepo.deleteByExpiresAtBefore(now);
        resetTokenRepo.deleteByExpiryDateBefore((now));

        System.out.println("Expired tokens cleaned");
    }
}