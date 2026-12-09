package com.uptimewatch.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.Instant;

public record MonitoringDiagnosticsResponse(
        boolean workerRunning,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
        Instant lastHeartbeatAt,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
        Instant lastPollAt,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
        Instant lastCheckCompletedAt,
        int enabledMonitors,
        int dueMonitors,
        int leasedMonitors,
        long checksCompleted,
        long checksFailed
) {
}
