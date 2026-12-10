package com.uptimewatch.service;

import com.uptimewatch.dto.ChangePasswordRequest;
import com.uptimewatch.dto.EmailChangeConfirmRequest;
import com.uptimewatch.dto.EmailChangeRequest;
import com.uptimewatch.dto.ProfileResponse;
import com.uptimewatch.dto.UpdateProfileRequest;
import com.uptimewatch.entity.EmailVerification;
import com.uptimewatch.entity.User;
import com.uptimewatch.exception.DuplicateEmailException;
import com.uptimewatch.exception.InvalidPasswordException;
import com.uptimewatch.exception.InvalidTokenException;
import com.uptimewatch.exception.ResourceNotFoundException;
import com.uptimewatch.repository.EmailVerificationRepository;
import com.uptimewatch.repository.UserRepository;
import com.uptimewatch.session.JwtSessionStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

@Service
public class ProfileService {

    private static final Logger logger = LoggerFactory.getLogger(ProfileService.class);
    private static final int TOKEN_LENGTH = 32;
    private static final int TOKEN_EXPIRATION_HOURS = 24;
    private static final int PASSWORD_MIN_LENGTH = 8;

    private final UserRepository userRepository;
    private final EmailVerificationRepository emailVerificationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtSessionStore sessionStore;
    private final ActivityService activityService;
    private final IEmailService emailService;

    public ProfileService(UserRepository userRepository,
                          EmailVerificationRepository emailVerificationRepository,
                          PasswordEncoder passwordEncoder,
                          JwtSessionStore sessionStore,
                          ActivityService activityService,
                          IEmailService emailService) {
        this.userRepository = userRepository;
        this.emailVerificationRepository = emailVerificationRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionStore = sessionStore;
        this.activityService = activityService;
        this.emailService = emailService;
    }

    public ProfileResponse getProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return new ProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant(),
                user.getAccountStatus()
        );
    }

    @Transactional
    public ProfileResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String oldFullName = user.getFullName();
        user.setFullName(request.getFullName().trim());
        userRepository.save(user);

        activityService.logActivity(userId, null, "PROFILE_UPDATED", null,
                "Updated profile information");

        logger.info("Profile updated for user: userId={}, oldName={}, newName={}",
                userId, oldFullName, user.getFullName());

        return toProfileResponse(user);
    }

    @Transactional
    public void changePassword(UUID userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new InvalidPasswordException("Current password is incorrect");
        }

        if (request.getCurrentPassword().equals(request.getNewPassword())) {
            throw new InvalidPasswordException("New password must be different from current password");
        }

        validatePasswordStrength(request.getNewPassword());

        String newPasswordHash = passwordEncoder.encode(request.getNewPassword());
        user.setPasswordHash(newPasswordHash);
        userRepository.save(user);

        activityService.logActivity(userId, null, "PASSWORD_CHANGED", null,
                "Changed account password");

        logger.info("Password changed for user: userId={}", userId);

        revokeAllUserSessions(userId);
    }

    @Transactional
    public void requestEmailChange(UUID userId, EmailChangeRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new InvalidPasswordException("Current password is incorrect");
        }

        String normalizedNewEmail = request.getNewEmail().trim().toLowerCase();

        if (normalizedNewEmail.equals(user.getEmail())) {
            throw new IllegalArgumentException("New email must be different from current email");
        }

        if (userRepository.existsByEmail(normalizedNewEmail)) {
            throw new DuplicateEmailException("An account with this email already exists");
        }

        if (emailVerificationRepository.existsByNewEmailAndConsumedAtIsNull(normalizedNewEmail)) {
            throw new IllegalStateException("A pending email change for this address already exists");
        }

        String token = generateSecureToken();
        String tokenHash = hashToken(token);
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);

        emailVerificationRepository.deleteByUserId(userId);

        EmailVerification verification = EmailVerification.create(userId, normalizedNewEmail, tokenHash, expiresAt);
        emailVerificationRepository.save(verification);

        emailService.sendEmailVerificationEmail(normalizedNewEmail, token, user.getFullName());

        logger.info("Email change requested for user: userId={}, newEmail={}", userId, normalizedNewEmail);
    }

    @Transactional
    public void confirmEmailChange(UUID userId, EmailChangeConfirmRequest request) {
        String tokenHash = hashToken(request.getToken());

        EmailVerification verification = emailVerificationRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new InvalidTokenException("Invalid or expired verification token"));

        if (!verification.getUserId().equals(userId)) {
            throw new InvalidTokenException("Invalid verification token");
        }

        if (!verification.isValid()) {
            if (verification.isExpired()) {
                throw new InvalidTokenException("Verification token has expired");
            }
            if (verification.isConsumed()) {
                throw new InvalidTokenException("Verification token has already been used");
            }
        }

        if (userRepository.existsByEmail(verification.getNewEmail())) {
            throw new DuplicateEmailException("An account with this email already exists");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String oldEmail = user.getEmail();
        user.setEmail(verification.getNewEmail());
        userRepository.save(user);

        verification.setConsumedAt(LocalDateTime.now());
        emailVerificationRepository.save(verification);

        activityService.logActivity(userId, null, "EMAIL_CHANGED", null,
                "Changed registered email address");

        logger.info("Email changed for user: userId={}, oldEmail={}, newEmail={}",
                userId, oldEmail, user.getEmail());

        revokeAllUserSessions(userId);
    }

    private void revokeAllUserSessions(UUID userId) {
        sessionStore.deleteAllSessionsForUser(userId);
        logger.info("All sessions revoked for user: userId={}", userId);
    }

    private String generateSecureToken() {
        SecureRandom secureRandom = new SecureRandom();
        byte[] tokenBytes = new byte[TOKEN_LENGTH];
        secureRandom.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }

    private String hashToken(String token) {
        return passwordEncoder.encode(token);
    }

    private boolean verifyTokenHash(String token, String tokenHash) {
        return passwordEncoder.matches(token, tokenHash);
    }

    private void validatePasswordStrength(String password) {
        if (password.length() < PASSWORD_MIN_LENGTH) {
            throw new InvalidPasswordException("Password must be at least " + PASSWORD_MIN_LENGTH + " characters");
        }

        boolean hasUppercase = !password.equals(password.toLowerCase());
        boolean hasLowercase = !password.equals(password.toUpperCase());
        boolean hasDigit = password.matches(".*\\d.*");
        boolean hasSpecial = !password.matches("[A-Za-z0-9]*");

        if (!hasUppercase || !hasLowercase || !hasDigit || !hasSpecial) {
            throw new InvalidPasswordException(
                    "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character"
            );
        }
    }

    private ProfileResponse toProfileResponse(User user) {
        return new ProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant(),
                user.getAccountStatus()
        );
    }
}
