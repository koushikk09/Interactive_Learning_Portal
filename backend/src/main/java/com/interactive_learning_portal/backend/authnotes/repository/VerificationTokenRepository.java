package com.interactive_learning_portal.backend.authnotes.repository;

import com.interactive_learning_portal.backend.authnotes.entity.VerificationToken;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.authnotes.enums.OtpPurpose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface VerificationTokenRepository
        extends JpaRepository<VerificationToken, Long> {

    Optional<VerificationToken> findByToken(String token);

    void deleteByExpiresAtBefore(LocalDateTime time);
    void deleteByUser(User user);
}