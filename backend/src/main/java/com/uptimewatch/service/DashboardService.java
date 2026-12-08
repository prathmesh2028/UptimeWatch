package com.uptimewatch.service;

import com.uptimewatch.dto.DashboardSummaryResponse;
import com.uptimewatch.monitoring.MonitorStatus;
import com.uptimewatch.repository.MonitorRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DashboardService {

    private final MonitorRepository monitorRepository;

    public DashboardService(MonitorRepository monitorRepository) {
        this.monitorRepository = monitorRepository;
    }

    public DashboardSummaryResponse getDashboardSummary(UUID userId) {
        long totalMonitors = monitorRepository.countByUserId(userId);
        long upMonitors = monitorRepository.countByUserIdAndStatus(userId, MonitorStatus.UP.name());
        long downMonitors = monitorRepository.countByUserIdAndStatus(userId, MonitorStatus.DOWN.name());
        long pendingMonitors = monitorRepository.countByUserIdAndStatus(userId, MonitorStatus.PENDING.name());
        long pausedMonitors = monitorRepository.countByUserIdAndStatus(userId, MonitorStatus.PAUSED.name());

        return new DashboardSummaryResponse(
                (int) totalMonitors,
                (int) upMonitors,
                (int) downMonitors,
                (int) pendingMonitors,
                (int) pausedMonitors,
                null,
                null,
                0,
                "30d",
                "24h"
        );
    }
}
