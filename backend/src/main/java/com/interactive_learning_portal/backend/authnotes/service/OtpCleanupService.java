package com.interactive_learning_portal.backend.authnotes.service;

import com.interactive_learning_portal.backend.authnotes.repository.OtpRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpCleanupService {
    private final OtpRepository otpRepository;

    @Transactional
    @Scheduled(fixedRate = 120000)
    public void deleteExpiredOtps(){
        otpRepository.deleteByExpiresAtBefore(LocalDateTime.now());
        log.info("Expired OTPs cleaned at {}",LocalDateTime.now());
    }
}
