package com.uptimewatch.dto;

import java.time.Instant;
import java.util.UUID;

public class ProfileResponse {

    private UUID id;
    private String fullName;
    private String email;
    private Instant createdAt;
    private String accountStatus;

    public ProfileResponse() {
    }

    public ProfileResponse(UUID id, String fullName, String email, Instant createdAt, String accountStatus) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.createdAt = createdAt;
        this.accountStatus = accountStatus;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }
}
