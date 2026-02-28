package com.interactive_learning_portal.backend.authnotes.service;

import com.interactive_learning_portal.backend.authnotes.entity.OtpVerification;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.authnotes.enums.OtpPurpose;
import com.interactive_learning_portal.backend.authnotes.repository.OtpRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OtpService {
    private final OtpRepository otpRepo;

    public String generateOtp(User user, OtpPurpose purpose) {

        String otp = String.valueOf(
                new Random().nextInt(900000) + 100000
        );

        OtpVerification entity = new OtpVerification();
        entity.setUser(user);
        entity.setIdentifier(user.getEmail());
        entity.setOtpCode(otp);
        entity.setPurpose(purpose);
        entity.setExpiresAt(LocalDateTime.now().plusMinutes(5));

        otpRepo.save(entity);

        return otp;
    }
}
