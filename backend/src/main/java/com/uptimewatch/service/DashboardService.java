package com.uptimewatch.service;

import com.uptimewatch.dto.DashboardSummaryResponse;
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
        long totalMonitors = monitorRepository.findByUserIdOrderByCreatedAtDesc(userId).size();

        return new DashboardSummaryResponse(
                (int) totalMonitors,
                null,
                null,
                null
        );
    }
}
