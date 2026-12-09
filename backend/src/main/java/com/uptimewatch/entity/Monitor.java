package com.uptimewatch.entity;

import com.uptimewatch.monitoring.MonitorStatus;
import jakarta.persistence.*;
import java.time.Instant;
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
    private Instant lastCheckedAt;

    @Column(name = "next_check_at")
    private Instant nextCheckAt;

    @Column(name = "last_success_at")
    private Instant lastSuccessAt;

    @Column(name = "last_response_time_ms")
    private Long lastResponseTimeMs;

    @Column(name = "consecutive_failures", nullable = false)
    private Integer consecutiveFailures = 0;

    @Column(name = "consecutive_successes", nullable = false)
    private Integer consecutiveSuccesses = 0;

    @Column(name = "first_failure_at")
    private Instant firstFailureAt;

    @Column(name = "check_lease_token")
    private UUID checkLeaseToken;

    @Column(name = "check_lease_until")
    private Instant checkLeaseUntil;

    @Column(name = "created_at", updatable = false, nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Monitor() {
    }

    public Monitor(UUID id, UUID userId, String name, String url, String normalizedUrl, String status,
                   Boolean enabled, Integer checkIntervalSeconds, Integer timeoutSeconds,
                   Integer expectedStatusMin, Integer expectedStatusMax,
                   Instant lastCheckedAt, Instant nextCheckAt, Instant lastSuccessAt,
                   Long lastResponseTimeMs, Integer consecutiveFailures, Integer consecutiveSuccesses,
                   Instant firstFailureAt, UUID checkLeaseToken, Instant checkLeaseUntil,
                   Instant createdAt, Instant updatedAt) {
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
        Instant now = Instant.now();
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
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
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

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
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

    public Instant getLastCheckedAt() {
        return lastCheckedAt;
    }

    public void setLastCheckedAt(Instant lastCheckedAt) {
        this.lastCheckedAt = lastCheckedAt;
    }

    public Instant getNextCheckAt() {
        return nextCheckAt;
    }

    public void setNextCheckAt(Instant nextCheckAt) {
        this.nextCheckAt = nextCheckAt;
    }

    public Instant getLastSuccessAt() {
        return lastSuccessAt;
    }

    public void setLastSuccessAt(Instant lastSuccessAt) {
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

    public Instant getFirstFailureAt() {
        return firstFailureAt;
    }

    public void setFirstFailureAt(Instant firstFailureAt) {
        this.firstFailureAt = firstFailureAt;
    }

    public UUID getCheckLeaseToken() {
        return checkLeaseToken;
    }

    public void setCheckLeaseToken(UUID checkLeaseToken) {
        this.checkLeaseToken = checkLeaseToken;
    }

    public Instant getCheckLeaseUntil() {
        return checkLeaseUntil;
    }

    public void setCheckLeaseUntil(Instant checkLeaseUntil) {
        this.checkLeaseUntil = checkLeaseUntil;
    }

    public MonitorStatus getMonitorStatus() {
        return MonitorStatus.valueOf(status);
    }

    public void setMonitorStatus(MonitorStatus monitorStatus) {
        this.status = monitorStatus.name();
    }
}
