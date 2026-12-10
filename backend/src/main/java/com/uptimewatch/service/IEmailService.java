package com.uptimewatch.service;

public interface IEmailService {
    void sendEmailVerificationEmail(String toEmail, String token, String fullName);
}
