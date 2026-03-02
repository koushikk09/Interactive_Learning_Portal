package com.interactive_learning_portal.backend.authnotes.service;

import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.authnotes.entity.VerificationToken;
import com.interactive_learning_portal.backend.authnotes.enums.OtpPurpose;
import com.interactive_learning_portal.backend.authnotes.repository.VerificationTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VerificationTokenService {

    private final VerificationTokenRepository tokenRepo;

    // ================= EMAIL LINK TOKEN =================
    public String generateEmailVerificationToken(User user) {

        String token = UUID.randomUUID().toString();

        VerificationToken entity = new VerificationToken();
        entity.setUser(user);
        entity.setToken(token);
        entity.setPurpose(OtpPurpose.EMAIL_VERIFICATION);
        entity.setVerified(false);
        entity.setExpiresAt(LocalDateTime.now().plusMinutes(30));

        tokenRepo.save(entity);

        return token;
    }

    // ================= OTP TOKEN =================
    public String generateOtp(User user, OtpPurpose purpose) {

        String otp = String.valueOf(
                new Random().nextInt(900000) + 100000
        );

        VerificationToken entity = new VerificationToken();
        entity.setUser(user);
        entity.setToken(otp);
        entity.setPurpose(purpose);
        entity.setVerified(false);
        entity.setExpiresAt(LocalDateTime.now().plusMinutes(5));

        tokenRepo.save(entity);

        return otp;
    }
}