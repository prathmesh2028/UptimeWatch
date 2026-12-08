package com.uptimewatch.monitoring;

import com.uptimewatch.repository.MonitorCheckRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@ConditionalOnProperty(name = "monitoring.worker.enabled", havingValue = "true")
public class MonitoringCleanupService {

    private static final Logger logger = LoggerFactory.getLogger(MonitoringCleanupService.class);

    private final MonitorCheckRepository monitorCheckRepository;

    @Value("${monitoring.check.retention.days:30}")
    private int retentionDays;

    private static final int BATCH_SIZE = 100;

    public MonitoringCleanupService(MonitorCheckRepository monitorCheckRepository) {
        this.monitorCheckRepository = monitorCheckRepository;
    }

    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void cleanupOldChecks() {
        logger.info("Starting cleanup of old monitor checks");

        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(retentionDays);
        int totalDeleted = 0;

        while (true) {
            Pageable pageable = PageRequest.of(0, BATCH_SIZE);
            var oldChecks = monitorCheckRepository.findOldChecksBefore(cutoffDate, pageable);

            if (oldChecks.isEmpty()) {
                break;
            }

            int deletedCount = oldChecks.size();
            monitorCheckRepository.deleteAll(oldChecks);
            totalDeleted += deletedCount;

            logger.debug("Deleted batch of {} old checks", deletedCount);

            if (oldChecks.size() < BATCH_SIZE) {
                break;
            }
        }

        logger.info("Completed cleanup of old monitor checks. Total deleted: {}", totalDeleted);
    }
}
