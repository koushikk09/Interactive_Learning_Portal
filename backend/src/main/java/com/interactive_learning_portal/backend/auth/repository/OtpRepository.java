package com.interactive_learning_portal.backend.auth.repository;

import com.interactive_learning_portal.backend.auth.entity.OtpVerification;
import com.interactive_learning_portal.backend.auth.enums.OtpPurpose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface OtpRepository extends JpaRepository<OtpVerification, Long> {

    Optional<OtpVerification>
    findTopByIdentifierAndPurposeOrderByCreatedAtDesc(
            String identifier,
            OtpPurpose purpose
    );
    void deleteByExpiresAtBefore(LocalDateTime time);
}