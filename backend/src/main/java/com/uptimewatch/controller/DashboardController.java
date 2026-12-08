package com.uptimewatch.controller;

import com.uptimewatch.dto.DashboardSummaryResponse;
import com.uptimewatch.monitoring.IncidentService;
import com.uptimewatch.monitoring.MonitorStatus;
import com.uptimewatch.repository.MonitorCheckRepository;
import com.uptimewatch.repository.MonitorRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final MonitorRepository monitorRepository;
    private final MonitorCheckRepository monitorCheckRepository;
    private final IncidentService incidentService;

    public DashboardController(MonitorRepository monitorRepository,
                              MonitorCheckRepository monitorCheckRepository,
                              IncidentService incidentService) {
        this.monitorRepository = monitorRepository;
        this.monitorCheckRepository = monitorCheckRepository;
        this.incidentService = incidentService;
    }

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponse> getSummary(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = getUserIdFromJwt(jwt);

        long totalMonitors = monitorRepository.countByUserId(userId);
        long upMonitors = monitorRepository.countByUserIdAndStatus(userId, MonitorStatus.UP.name());
        long downMonitors = monitorRepository.countByUserIdAndStatus(userId, MonitorStatus.DOWN.name());
        long pendingMonitors = monitorRepository.countByUserIdAndStatus(userId, MonitorStatus.PENDING.name());
        long pausedMonitors = monitorRepository.countByUserIdAndStatus(userId, MonitorStatus.PAUSED.name());

        long activeIncidents = incidentService.countOpenIncidents(userId);

        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        long totalChecks = monitorCheckRepository.countByUserIdAndCheckedAtAfter(userId, thirtyDaysAgo);
        Double overallUptimePercentage = null;

        if (totalChecks > 0) {
            long successfulChecks = monitorCheckRepository.countSuccessfulByUserIdAndCheckedAtAfter(userId, thirtyDaysAgo);
            overallUptimePercentage = (successfulChecks * 100.0) / totalChecks;
        }

        LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);
        Long averageResponseTimeMs = monitorCheckRepository.averageResponseTimeByUserIdAndCheckedAtAfter(userId, twentyFourHoursAgo);

        DashboardSummaryResponse response = new DashboardSummaryResponse(
                (int) totalMonitors,
                (int) upMonitors,
                (int) downMonitors,
                (int) pendingMonitors,
                (int) pausedMonitors,
                overallUptimePercentage,
                averageResponseTimeMs != null ? averageResponseTimeMs.doubleValue() : null,
                (int) activeIncidents,
                "30d",
                "24h"
        );

        return ResponseEntity.ok(response);
    }

    private UUID getUserIdFromJwt(Jwt jwt) {
        return UUID.fromString(jwt.getClaimAsString("userId"));
    }
}
