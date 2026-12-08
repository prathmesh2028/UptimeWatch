package com.uptimewatch.entity;

import com.uptimewatch.monitoring.MonitorStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "monitors", schema = "uptimewatch",
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "normalized_url"}))
public class Monitor {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "url", nullable = false)
    private String url;

    @Column(name = "normalized_url", nullable = false)
    private String normalizedUrl;

    @Column(name = "status", nullable = false)
    private String status = "PENDING";

    @Column(name = "enabled", nullable = false)
    private Boolean enabled = true;

    @Column(name = "check_interval_seconds", nullable = false)
    private Integer checkIntervalSeconds = 300;

    @Column(name = "timeout_seconds", nullable = false)
    private Integer timeoutSeconds = 10;

    @Column(name = "expected_status_min", nullable = false)
    private Integer expectedStatusMin = 200;

    @Column(name = "expected_status_max", nullable = false)
    private Integer expectedStatusMax = 399;

    @Column(name = "last_checked_at")
    private LocalDateTime lastCheckedAt;

    @Column(name = "next_check_at")
    private LocalDateTime nextCheckAt;

    @Column(name = "last_success_at")
    private LocalDateTime lastSuccessAt;

    @Column(name = "last_response_time_ms")
    private Long lastResponseTimeMs;

    @Column(name = "consecutive_failures", nullable = false)
    private Integer consecutiveFailures = 0;

    @Column(name = "consecutive_successes", nullable = false)
    private Integer consecutiveSuccesses = 0;

    @Column(name = "first_failure_at")
    private LocalDateTime firstFailureAt;

    @Column(name = "check_lease_token")
    private UUID checkLeaseToken;

    @Column(name = "check_lease_until")
    private LocalDateTime checkLeaseUntil;

    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Monitor() {
    }

    public Monitor(UUID id, UUID userId, String name, String url, String normalizedUrl, String status,
                   Boolean enabled, Integer checkIntervalSeconds, Integer timeoutSeconds,
                   Integer expectedStatusMin, Integer expectedStatusMax,
                   LocalDateTime lastCheckedAt, LocalDateTime nextCheckAt, LocalDateTime lastSuccessAt,
                   Long lastResponseTimeMs, Integer consecutiveFailures, Integer consecutiveSuccesses,
                   LocalDateTime firstFailureAt, UUID checkLeaseToken, LocalDateTime checkLeaseUntil,
                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.url = url;
        this.normalizedUrl = normalizedUrl;
        this.status = status;
        this.enabled = enabled;
        this.checkIntervalSeconds = checkIntervalSeconds;
        this.timeoutSeconds = timeoutSeconds;
        this.expectedStatusMin = expectedStatusMin;
        this.expectedStatusMax = expectedStatusMax;
        this.lastCheckedAt = lastCheckedAt;
        this.nextCheckAt = nextCheckAt;
        this.lastSuccessAt = lastSuccessAt;
        this.lastResponseTimeMs = lastResponseTimeMs;
        this.consecutiveFailures = consecutiveFailures;
        this.consecutiveSuccesses = consecutiveSuccesses;
        this.firstFailureAt = firstFailureAt;
        this.checkLeaseToken = checkLeaseToken;
        this.checkLeaseUntil = checkLeaseUntil;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Monitor create(UUID userId, String name, String url) {
        LocalDateTime now = LocalDateTime.now();
        return new Monitor(
            null,
            userId,
            name,
            url,
            normalizeUrl(url),
            "PENDING",
            true,
            300,
            10,
            200,
            399,
            null,
            now,
            null,
            null,
            0,
            0,
            null,
            null,
            null,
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

    private static String normalizeUrl(String url) {
        if (url == null) {
            return "";
        }
        return url.toLowerCase().trim();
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
        this.normalizedUrl = normalizeUrl(url);
    }

    public String getNormalizedUrl() {
        return normalizedUrl;
    }

    public void setNormalizedUrl(String normalizedUrl) {
        this.normalizedUrl = normalizedUrl;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public Integer getCheckIntervalSeconds() {
        return checkIntervalSeconds;
    }

    public void setCheckIntervalSeconds(Integer checkIntervalSeconds) {
        this.checkIntervalSeconds = checkIntervalSeconds;
    }

    public Integer getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(Integer timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    public Integer getExpectedStatusMin() {
        return expectedStatusMin;
    }

    public void setExpectedStatusMin(Integer expectedStatusMin) {
        this.expectedStatusMin = expectedStatusMin;
    }

    public Integer getExpectedStatusMax() {
        return expectedStatusMax;
    }

    public void setExpectedStatusMax(Integer expectedStatusMax) {
        this.expectedStatusMax = expectedStatusMax;
    }

    public LocalDateTime getLastCheckedAt() {
        return lastCheckedAt;
    }

    public void setLastCheckedAt(LocalDateTime lastCheckedAt) {
        this.lastCheckedAt = lastCheckedAt;
    }

    public LocalDateTime getNextCheckAt() {
        return nextCheckAt;
    }

    public void setNextCheckAt(LocalDateTime nextCheckAt) {
        this.nextCheckAt = nextCheckAt;
    }

    public LocalDateTime getLastSuccessAt() {
        return lastSuccessAt;
    }

    public void setLastSuccessAt(LocalDateTime lastSuccessAt) {
        this.lastSuccessAt = lastSuccessAt;
    }

    public Long getLastResponseTimeMs() {
        return lastResponseTimeMs;
    }

    public void setLastResponseTimeMs(Long lastResponseTimeMs) {
        this.lastResponseTimeMs = lastResponseTimeMs;
    }

    public Integer getConsecutiveFailures() {
        return consecutiveFailures;
    }

    public void setConsecutiveFailures(Integer consecutiveFailures) {
        this.consecutiveFailures = consecutiveFailures;
    }

    public Integer getConsecutiveSuccesses() {
        return consecutiveSuccesses;
    }

    public void setConsecutiveSuccesses(Integer consecutiveSuccesses) {
        this.consecutiveSuccesses = consecutiveSuccesses;
    }

    public LocalDateTime getFirstFailureAt() {
        return firstFailureAt;
    }

    public void setFirstFailureAt(LocalDateTime firstFailureAt) {
        this.firstFailureAt = firstFailureAt;
    }

    public UUID getCheckLeaseToken() {
        return checkLeaseToken;
    }

    public void setCheckLeaseToken(UUID checkLeaseToken) {
        this.checkLeaseToken = checkLeaseToken;
    }

    public LocalDateTime getCheckLeaseUntil() {
        return checkLeaseUntil;
    }

    public void setCheckLeaseUntil(LocalDateTime checkLeaseUntil) {
        this.checkLeaseUntil = checkLeaseUntil;
    }

    public MonitorStatus getMonitorStatus() {
        return MonitorStatus.valueOf(status);
    }

    public void setMonitorStatus(MonitorStatus monitorStatus) {
        this.status = monitorStatus.name();
    }
}
