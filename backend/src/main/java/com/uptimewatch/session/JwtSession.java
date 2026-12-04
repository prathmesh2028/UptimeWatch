package com.uptimewatch.session;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public class JwtSession {

    private String jti;
    private UUID userId;
    private String email;
    private String fullName;
    private Instant issuedAt;
    private Instant expiresAt;
    private String status;

    public JwtSession() {
    }

    public JwtSession(String jti, UUID userId, String email, String fullName,
                      Instant issuedAt, Instant expiresAt, String status) {
        this.jti = jti;
        this.userId = userId;
        this.email = email;
        this.fullName = fullName;
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
        this.status = status;
    }

    public static JwtSession create(String jti, UUID userId, String email, String fullName,
                                    Instant issuedAt, Instant expiresAt) {
        return new JwtSession(jti, userId, email, fullName, issuedAt, expiresAt, "ACTIVE");
    }

    public String getJti() {
        return jti;
    }

    public void setJti(String jti) {
        this.jti = jti;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(Instant issuedAt) {
        this.issuedAt = issuedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isActive() {
        return "ACTIVE".equals(status) && Instant.now().isBefore(expiresAt);
    }
}
