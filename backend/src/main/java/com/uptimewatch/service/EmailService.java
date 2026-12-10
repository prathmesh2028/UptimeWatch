package com.uptimewatch.service;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "spring.mail.enabled", havingValue = "true")
public class EmailService implements IEmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Value("${app.email.verification-url:http://localhost:5173/settings/profile}")
    private String verificationUrl;

    @Value("${app.email.from:collegestudy2028@gmail.com}")
    private String fromEmail;

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendEmailVerificationEmail(String toEmail, String token, String fullName) {
        String verificationLink = verificationUrl + "?token=" + token;

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Verify your email address - UptimeWatch");

            String emailContent = buildEmailContent(fullName, verificationLink);
            helper.setText(emailContent, true);

            mailSender.send(message);
            logger.info("Email verification sent successfully to: {}", toEmail);
        } catch (Exception e) {
            logger.error("Failed to send email verification to: {}", toEmail, e);
            throw new RuntimeException("Failed to send verification email. Please try again later.", e);
        }
    }

    private String buildEmailContent(String fullName, String verificationLink) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background: #1e3a5f; color: white; padding: 20px; text-align: center; }
                    .content { padding: 30px 20px; background: #f9f9f9; }
                    .button { display: inline-block; padding: 12px 24px; background: #1e3a5f; color: white; text-decoration: none; border-radius: 4px; margin: 20px 0; }
                    .footer { text-align: center; padding: 20px; color: #666; font-size: 12px; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>UptimeWatch</h1>
                    </div>
                    <div class="content">
                        <h2>Email Verification</h2>
                        <p>Hello %s,</p>
                        <p>You requested to change your email address for your UptimeWatch account. Please click the button below to verify your new email address:</p>
                        <div style="text-align: center;">
                            <a href="%s" class="button">Verify Email Address</a>
                        </div>
                        <p>Or copy and paste this link into your browser:</p>
                        <p style="word-break: break-all; color: #1e3a5f;">%s</p>
                        <p><strong>This link will expire in 24 hours.</strong></p>
                        <p>If you did not request this change, please ignore this email.</p>
                    </div>
                    <div class="footer">
                        <p>&copy; 2024 UptimeWatch. All rights reserved.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(fullName, verificationLink, verificationLink);
    }
}
