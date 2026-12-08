package com.uptimewatch.monitoring;

import com.uptimewatch.entity.Monitor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Component
@ConditionalOnProperty(name = "monitoring.worker.enabled", havingValue = "true")
public class MonitoringScheduler {

    private static final Logger logger = LoggerFactory.getLogger(MonitoringScheduler.class);

    private final MonitorClaimService monitorClaimService;
    private final MonitorExecutionService monitorExecutionService;
    private final MonitorResultPersistenceService monitorResultPersistenceService;
    private final Executor monitoringTaskExecutor;

    @Value("${monitoring.batch.size:25}")
    private int batchSize;

    private Instant lastExecutionTime;
    private long totalChecksCompleted = 0;
    private long totalChecksFailed = 0;

    public MonitoringScheduler(MonitorClaimService monitorClaimService,
                              MonitorExecutionService monitorExecutionService,
                              MonitorResultPersistenceService monitorResultPersistenceService,
                              Executor monitoringTaskExecutor) {
        this.monitorClaimService = monitorClaimService;
        this.monitorExecutionService = monitorExecutionService;
        this.monitorResultPersistenceService = monitorResultPersistenceService;
        this.monitoringTaskExecutor = monitoringTaskExecutor;
    }

    @Scheduled(fixedDelayString = "${monitoring.poll.interval.ms:5000}")
    public void processDueMonitors() {
        try {
            lastExecutionTime = Instant.now();
            logger.debug("Monitoring scheduler execution started");

            monitorClaimService.cleanupExpiredLeases();

            List<Monitor> claimedMonitors = monitorClaimService.claimDueMonitors(batchSize);

            if (claimedMonitors.isEmpty()) {
                logger.debug("No due monitors to process");
                return;
            }

            logger.info("Processing {} claimed monitors", claimedMonitors.size());

            @SuppressWarnings("unchecked")
            List<CompletableFuture<Void>> futures = (List<CompletableFuture<Void>>) (List<?>) claimedMonitors.stream()
                    .map(monitor -> CompletableFuture.runAsync(() -> processMonitor(monitor), monitoringTaskExecutor))
                    .toList();

            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

            logger.info("Completed processing {} monitors", claimedMonitors.size());

        } catch (Exception e) {
            logger.error("Error in monitoring scheduler", e);
        }
    }

    private void processMonitor(Monitor monitor) {
        UUID leaseToken = monitor.getCheckLeaseToken();
        UUID checkRunId = monitorExecutionService.generateCheckRunId();
        LocalDateTime checkedAt = LocalDateTime.now();

        try {
            MonitoringResult result = monitorExecutionService.executeCheck(monitor);

            monitorResultPersistenceService.persistCheckResult(
                    monitor.getId(),
                    monitor.getUserId(),
                    checkRunId,
                    result,
                    checkedAt
            );

            totalChecksCompleted++;
            if (result.isFailure()) {
                totalChecksFailed++;
            }

            logger.debug("Check completed for monitor: {}, result: {}", monitor.getId(), result.getResult());

        } catch (Exception e) {
            logger.error("Error processing monitor: {}", monitor.getId(), e);
            totalChecksFailed++;
        } finally {
            monitorClaimService.releaseMonitor(monitor.getId(), leaseToken);
        }
    }

    public Instant getLastExecutionTime() {
        return lastExecutionTime;
    }

    public long getTotalChecksCompleted() {
        return totalChecksCompleted;
    }

    public long getTotalChecksFailed() {
        return totalChecksFailed;
    }
}
