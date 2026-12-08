package com.uptimewatch.monitoring;

import com.uptimewatch.entity.Monitor;
import com.uptimewatch.repository.MonitorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class MonitorClaimService {

    private static final Logger logger = LoggerFactory.getLogger(MonitorClaimService.class);

    private final MonitorRepository monitorRepository;
    private final int leaseDurationSeconds;

    public MonitorClaimService(MonitorRepository monitorRepository,
                               @Value("${monitoring.check.timeout.seconds:10}") int timeoutSeconds) {
        this.monitorRepository = monitorRepository;
        this.leaseDurationSeconds = timeoutSeconds * 3;
    }

    @Transactional
    public List<Monitor> claimDueMonitors(int batchSize) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime leaseExpiry = now.plusSeconds(leaseDurationSeconds);

        List<Monitor> dueMonitors = monitorRepository.findDueMonitorsWithLock(now);

        if (dueMonitors.isEmpty()) {
            return List.of();
        }

        int claimCount = Math.min(batchSize, dueMonitors.size());
        List<Monitor> claimed = dueMonitors.subList(0, claimCount);

        for (Monitor monitor : claimed) {
            UUID leaseToken = UUID.randomUUID();
            monitor.setCheckLeaseToken(leaseToken);
            monitor.setCheckLeaseUntil(leaseExpiry);
        }

        monitorRepository.saveAll(claimed);

        logger.debug("MONITORING_CLAIMED - count: {}", claimed.size());
        return claimed;
    }

    @Transactional
    public boolean releaseMonitor(UUID monitorId, UUID leaseToken) {
        return monitorRepository.findById(monitorId).map(monitor -> {
            if (leaseToken.equals(monitor.getCheckLeaseToken())) {
                monitor.setCheckLeaseToken(null);
                monitor.setCheckLeaseUntil(null);
                monitorRepository.save(monitor);
                logger.debug("MONITORING_RELEASED - monitor_id: {}", monitorId);
                return true;
            }
            logger.warn("MONITORING_LEASE_MISMATCH - monitor_id: {}", monitorId);
            return false;
        }).orElse(false);
    }

    @Transactional
    public void cleanupExpiredLeases() {
        LocalDateTime now = LocalDateTime.now();
        List<Monitor> monitors = monitorRepository.findDueMonitors(now);

        int cleanedCount = 0;
        for (Monitor monitor : monitors) {
            if (monitor.getCheckLeaseUntil() != null && monitor.getCheckLeaseUntil().isBefore(now)) {
                monitor.setCheckLeaseToken(null);
                monitor.setCheckLeaseUntil(null);
                monitorRepository.save(monitor);
                cleanedCount++;
            }
        }

        if (cleanedCount > 0) {
            logger.debug("MONITORING_LEASES_CLEANED - count: {}", cleanedCount);
        }
    }

    @Transactional(readOnly = true)
    public int getEnabledMonitorCount() {
        return (int) monitorRepository.countEnabledMonitors();
    }

    @Transactional(readOnly = true)
    public int getDueMonitorCount() {
        return (int) monitorRepository.countDueMonitors(LocalDateTime.now());
    }
}
