package com.uptimewatch.dto;

import java.time.Instant;

public record MonitoringDiagnosticsResponse(
        boolean workerRunning,
        Instant lastHeartbeatAt,
        Instant lastPollAt,
        Instant lastCheckCompletedAt,
        int enabledMonitors,
        int dueMonitors,
        int leasedMonitors,
        long checksCompleted,
        long checksFailed
) {
}
