package com.uptimewatch.repository;

import com.uptimewatch.entity.EmailVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmailVerificationRepository extends JpaRepository<EmailVerification, UUID> {
    Optional<EmailVerification> findByTokenHash(String tokenHash);

    Optional<EmailVerification> findByUserIdAndConsumedAtIsNull(UUID userId);

    boolean existsByNewEmailAndConsumedAtIsNull(String newEmail);

    void deleteByExpiresAtBefore(LocalDateTime now);

    void deleteByUserId(UUID userId);
}
