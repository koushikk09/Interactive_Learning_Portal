package com.interactive_learning_portal.backend.auth.service;

import com.interactive_learning_portal.backend.auth.entity.OtpVerification;
import com.interactive_learning_portal.backend.auth.entity.User;
import com.interactive_learning_portal.backend.auth.enums.OtpPurpose;
import com.interactive_learning_portal.backend.auth.repository.OtpRepository;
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
