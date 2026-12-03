package com.uptimewatch.entity;

import java.time.LocalDateTime;
import java.util.UUID;

public class User {
    private final UUID id;
    private String fullName;
    private String email;
    private String passwordHash;
    private final LocalDateTime createdAt;

    public User(UUID id, String fullName, String email, String passwordHash, LocalDateTime createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
    }

    public static User create(String fullName, String email, String passwordHash) {
        return new User(
            UUID.randomUUID(),
            fullName,
            email,
            passwordHash,
            LocalDateTime.now()
        );
    }

    public UUID getId() {
        return id;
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

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
