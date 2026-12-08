package com.uptimewatch.controller;

import com.uptimewatch.dto.MonitoringDiagnosticsResponse;
import com.uptimewatch.entity.WorkerHeartbeat;
import com.uptimewatch.monitoring.MonitoringScheduler;
import com.uptimewatch.repository.WorkerHeartbeatRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/monitoring")
public class MonitoringDiagnosticsController {

    private static final Logger logger = LoggerFactory.getLogger(MonitoringDiagnosticsController.class);

    private final WorkerHeartbeatRepository workerHeartbeatRepository;
    private final MonitoringScheduler monitoringScheduler;

    public MonitoringDiagnosticsController(WorkerHeartbeatRepository workerHeartbeatRepository,
                                          MonitoringScheduler monitoringScheduler) {
        this.workerHeartbeatRepository = workerHeartbeatRepository;
        this.monitoringScheduler = monitoringScheduler;
    }

    @GetMapping("/diagnostics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MonitoringDiagnosticsResponse> getDiagnostics() {
        Optional<WorkerHeartbeat> heartbeatOpt = workerHeartbeatRepository.findAll().stream().findFirst();

        if (heartbeatOpt.isEmpty()) {
            return ResponseEntity.ok(new MonitoringDiagnosticsResponse(
                    false,
                    null,
                    null,
                    null,
                    0,
                    0,
                    0,
                    0,
                    0
            ));
        }

        WorkerHeartbeat heartbeat = heartbeatOpt.get();

        return ResponseEntity.ok(new MonitoringDiagnosticsResponse(
                "RUNNING".equals(heartbeat.getStatus()) || "DEGRADED".equals(heartbeat.getStatus()),
                toInstant(heartbeat.getLastHeartbeatAt()),
                toInstant(heartbeat.getLastPollAt()),
                toInstant(heartbeat.getLastCheckCompletedAt()),
                heartbeat.getEnabledMonitorsCount() != null ? heartbeat.getEnabledMonitorsCount() : 0,
                heartbeat.getDueMonitorsCount() != null ? heartbeat.getDueMonitorsCount() : 0,
                heartbeat.getLeasedMonitorsCount() != null ? heartbeat.getLeasedMonitorsCount() : 0,
                heartbeat.getTotalChecksCompleted() != null ? heartbeat.getTotalChecksCompleted() : 0,
                heartbeat.getTotalChecksFailed() != null ? heartbeat.getTotalChecksFailed() : 0
        ));
    }

    private Instant toInstant(java.time.LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return localDateTime.atZone(ZoneId.systemDefault()).toInstant();
    }
}
