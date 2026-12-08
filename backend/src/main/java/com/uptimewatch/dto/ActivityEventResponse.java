package com.uptimewatch.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class ActivityEventResponse {

    private UUID id;
    private UUID userId;
    private UUID monitorId;
    private String eventType;
    private String monitorNameSnapshot;
    private String message;
    private LocalDateTime createdAt;

    public ActivityEventResponse() {
    }

    public ActivityEventResponse(UUID id, UUID userId, UUID monitorId, String eventType,
                                 String monitorNameSnapshot, String message, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.monitorId = monitorId;
        this.eventType = eventType;
        this.monitorNameSnapshot = monitorNameSnapshot;
        this.message = message;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getMonitorId() {
        return monitorId;
    }

    public void setMonitorId(UUID monitorId) {
        this.monitorId = monitorId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getMonitorNameSnapshot() {
        return monitorNameSnapshot;
    }

    public void setMonitorNameSnapshot(String monitorNameSnapshot) {
        this.monitorNameSnapshot = monitorNameSnapshot;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
