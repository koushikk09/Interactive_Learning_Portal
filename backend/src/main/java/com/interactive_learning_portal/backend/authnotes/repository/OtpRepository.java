package com.interactive_learning_portal.backend.authnotes.repository;

import com.interactive_learning_portal.backend.authnotes.entity.OtpVerification;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.authnotes.enums.OtpPurpose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface OtpRepository extends JpaRepository<OtpVerification, Long> {

    Optional<OtpVerification>
    findTopByUserAndOtpCodeAndPurposeOrderByCreatedAtDesc(
            User user,
            String otpCode,
            OtpPurpose purpose
    );
    void deleteByExpiresAtBefore(LocalDateTime time);
}