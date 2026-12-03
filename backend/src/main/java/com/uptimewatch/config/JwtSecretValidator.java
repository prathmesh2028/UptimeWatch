package com.uptimewatch.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Base64;

@Component
public class JwtSecretValidator {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @EventListener(ApplicationReadyEvent.class)
    public void validateJwtSecret() {
        if (jwtSecret == null || jwtSecret.trim().isEmpty()) {
            throw new IllegalStateException(
                "JWT secret is not configured. Please set the UPTIMEWATCH_JWT_SECRET environment variable."
            );
        }

        try {
            byte[] decoded = Base64.getDecoder().decode(jwtSecret);
            if (decoded.length < 32) {
                throw new IllegalStateException(
                    "JWT secret must be at least 256 bits (32 bytes) when Base64 decoded. " +
                    "Current length: " + decoded.length + " bytes. " +
                    "Generate a secure secret using: " +
                    "PowerShell: [Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Minimum 0 -Maximum 256 }))"
                );
            }
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                "JWT secret must be a valid Base64-encoded string. " +
                "Generate a secure secret using: " +
                "PowerShell: [Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Minimum 0 -Maximum 256 }))"
            );
        }
    }
}
