package com.uptimewatch.entity;

import com.uptimewatch.monitoring.IncidentStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "incidents", schema = "uptimewatch")
public class Incident {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "monitor_id", nullable = false)
    private UUID monitorId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "duration_ms")
    private Long durationMs;

    @Column(name = "reason")
    private String reason;

    @Column(name = "last_error_message")
    private String lastErrorMessage;

    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Incident() {
    }

    public Incident(UUID id, UUID monitorId, UUID userId, String status,
                   LocalDateTime startedAt, LocalDateTime resolvedAt, Long durationMs,
                   String reason, String lastErrorMessage,
                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.monitorId = monitorId;
        this.userId = userId;
        this.status = status;
        this.startedAt = startedAt;
        this.resolvedAt = resolvedAt;
        this.durationMs = durationMs;
        this.reason = reason;
        this.lastErrorMessage = lastErrorMessage;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Incident create(UUID monitorId, UUID userId, LocalDateTime startedAt, String reason, String lastErrorMessage) {
        LocalDateTime now = LocalDateTime.now();
        return new Incident(
            null,
            monitorId,
            userId,
            IncidentStatus.OPEN.name(),
            startedAt,
            null,
            null,
            reason,
            lastErrorMessage,
            now,
            now
        );
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getMonitorId() {
        return monitorId;
    }

    public void setMonitorId(UUID monitorId) {
        this.monitorId = monitorId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public IncidentStatus getIncidentStatus() {
        return IncidentStatus.valueOf(status);
    }

    public void setIncidentStatus(IncidentStatus incidentStatus) {
        this.status = incidentStatus.name();
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public Long getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(Long durationMs) {
        this.durationMs = durationMs;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getLastErrorMessage() {
        return lastErrorMessage;
    }

    public void setLastErrorMessage(String lastErrorMessage) {
        this.lastErrorMessage = lastErrorMessage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
