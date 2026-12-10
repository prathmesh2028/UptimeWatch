package com.uptimewatch.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnMissingBean(EmailService.class)
public class EmailServiceFallback implements IEmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailServiceFallback.class);

    @Value("${app.email.verification-url:http://localhost:5173/settings/profile}")
    private String verificationUrl;

    @Override
    public void sendEmailVerificationEmail(String toEmail, String token, String fullName) {
        String verificationLink = verificationUrl + "?token=" + token;

        logger.warn("Email sending is disabled. Enable it by setting APP_EMAIL_ENABLED=true");
        logger.info("Email verification would be sent to: {}", toEmail);
        logger.info("Verification link (for development): {}", verificationLink);
    }
}
