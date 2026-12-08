package com.uptimewatch.entity;

import com.uptimewatch.monitoring.CheckResult;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "monitor_checks", schema = "uptimewatch")
public class MonitorCheck {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "monitor_id", nullable = false)
    private UUID monitorId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "check_run_id", nullable = false, unique = true)
    private UUID checkRunId;

    @Column(name = "checked_at", nullable = false)
    private LocalDateTime checkedAt;

    @Column(name = "completed_at", nullable = false)
    private LocalDateTime completedAt;

    @Column(name = "response_time_ms")
    private Long responseTimeMs;

    @Column(name = "http_status_code")
    private Integer httpStatusCode;

    @Column(name = "result", nullable = false)
    private String result;

    @Column(name = "error_code")
    private String errorCode;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;

    public MonitorCheck() {
    }

    public MonitorCheck(UUID id, UUID monitorId, UUID userId, UUID checkRunId,
                       LocalDateTime checkedAt, LocalDateTime completedAt, Long responseTimeMs,
                       Integer httpStatusCode, String result, String errorCode, String errorMessage,
                       LocalDateTime createdAt) {
        this.id = id;
        this.monitorId = monitorId;
        this.userId = userId;
        this.checkRunId = checkRunId;
        this.checkedAt = checkedAt;
        this.completedAt = completedAt;
        this.responseTimeMs = responseTimeMs;
        this.httpStatusCode = httpStatusCode;
        this.result = result;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.createdAt = createdAt;
    }

    public static MonitorCheck create(UUID monitorId, UUID userId, UUID checkRunId,
                                     LocalDateTime checkedAt, LocalDateTime completedAt,
                                     Long responseTimeMs, Integer httpStatusCode,
                                     CheckResult result, String errorCode, String errorMessage) {
        return new MonitorCheck(
            null,
            monitorId,
            userId,
            checkRunId,
            checkedAt,
            completedAt,
            responseTimeMs,
            httpStatusCode,
            result.name(),
            errorCode,
            errorMessage,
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

    public UUID getCheckRunId() {
        return checkRunId;
    }

    public void setCheckRunId(UUID checkRunId) {
        this.checkRunId = checkRunId;
    }

    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }

    public void setCheckedAt(LocalDateTime checkedAt) {
        this.checkedAt = checkedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public Long getResponseTimeMs() {
        return responseTimeMs;
    }

    public void setResponseTimeMs(Long responseTimeMs) {
        this.responseTimeMs = responseTimeMs;
    }

    public Integer getHttpStatusCode() {
        return httpStatusCode;
    }

    public void setHttpStatusCode(Integer httpStatusCode) {
        this.httpStatusCode = httpStatusCode;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public CheckResult getCheckResult() {
        return CheckResult.valueOf(result);
    }

    public void setCheckResult(CheckResult checkResult) {
        this.result = checkResult.name();
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
