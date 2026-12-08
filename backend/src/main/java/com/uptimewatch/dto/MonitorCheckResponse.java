package com.uptimewatch.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class MonitorCheckResponse {

    private UUID id;
    private UUID monitorId;
    private UUID userId;
    private LocalDateTime checkedAt;
    private LocalDateTime completedAt;
    private Long responseTimeMs;
    private Integer httpStatusCode;
    private String result;
    private String errorCode;
    private String errorMessage;
    private LocalDateTime createdAt;

    public MonitorCheckResponse() {
    }

    public MonitorCheckResponse(UUID id, UUID monitorId, UUID userId, LocalDateTime checkedAt,
                               LocalDateTime completedAt, Long responseTimeMs, Integer httpStatusCode,
                               String result, String errorCode, String errorMessage, LocalDateTime createdAt) {
        this.id = id;
        this.monitorId = monitorId;
        this.userId = userId;
        this.checkedAt = checkedAt;
        this.completedAt = completedAt;
        this.responseTimeMs = responseTimeMs;
        this.httpStatusCode = httpStatusCode;
        this.result = result;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.createdAt = createdAt;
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
