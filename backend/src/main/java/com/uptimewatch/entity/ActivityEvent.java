package com.uptimewatch.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "activity_events", schema = "uptimewatch")
public class ActivityEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "monitor_id")
    private UUID monitorId;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(name = "monitor_name_snapshot")
    private String monitorNameSnapshot;

    @Column(name = "message", nullable = false)
    private String message;

    @Column(name = "metadata", columnDefinition = "text")
    private String metadata;

    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;

    public ActivityEvent() {
    }

    public ActivityEvent(UUID id, UUID userId, UUID monitorId, String eventType, String monitorNameSnapshot,
                         String message, String metadata, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.monitorId = monitorId;
        this.eventType = eventType;
        this.monitorNameSnapshot = monitorNameSnapshot;
        this.message = message;
        this.metadata = metadata;
        this.createdAt = createdAt;
    }

    public static ActivityEvent create(UUID userId, UUID monitorId, String eventType, String monitorNameSnapshot,
                                       String message) {
        return new ActivityEvent(
            null,
            userId,
            monitorId,
            eventType,
            monitorNameSnapshot,
            message,
            null,
            LocalDateTime.now()
        );
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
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

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
