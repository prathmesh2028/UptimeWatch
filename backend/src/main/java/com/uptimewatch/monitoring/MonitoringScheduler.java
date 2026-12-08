package com.uptimewatch.monitoring;

import com.uptimewatch.entity.Monitor;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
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
    private final WorkerHeartbeatService workerHeartbeatService;
    private final Executor monitoringTaskExecutor;

    @Value("${monitoring.batch.size:25}")
    private int batchSize;

    @Value("${monitoring.poll.interval.ms:5000}")
    private long pollIntervalMs;

    @Value("${monitoring.worker.concurrency:10}")
    private int workerConcurrency;

    private Instant lastExecutionTime;
    private long totalChecksCompleted = 0;
    private long totalChecksFailed = 0;

    public MonitoringScheduler(MonitorClaimService monitorClaimService,
                              MonitorExecutionService monitorExecutionService,
                              MonitorResultPersistenceService monitorResultPersistenceService,
                              WorkerHeartbeatService workerHeartbeatService,
                              Executor monitoringTaskExecutor) {
        this.monitorClaimService = monitorClaimService;
        this.monitorExecutionService = monitorExecutionService;
        this.monitorResultPersistenceService = monitorResultPersistenceService;
        this.workerHeartbeatService = workerHeartbeatService;
        this.monitoringTaskExecutor = monitoringTaskExecutor;
    }

    @PostConstruct
    public void initialize() {
        logger.info("MONITORING_WORKER_ENABLED - true");
        logger.info("MONITORING_CONFIGURATION_LOADED - poll_interval_ms: {}, batch_size: {}, max_concurrent_checks: {}",
                pollIntervalMs, batchSize, workerConcurrency);
        workerHeartbeatService.initializeWorker();
        logger.info("MONITORING_WORKER_HEARTBEAT_STARTED - worker_id: {}", workerHeartbeatService.getWorkerId());
        logger.info("MONITORING_POLLING_STARTED - interval: {}ms", pollIntervalMs);
    }

    @PreDestroy
    public void shutdown() {
        logger.info("MONITORING_WORKER_SHUTDOWN_INITIATED");
        workerHeartbeatService.shutdownWorker();
    }

    @Scheduled(fixedDelayString = "${monitoring.poll.interval.ms:5000}")
    public void processDueMonitors() {
        try {
            lastExecutionTime = Instant.now();
            workerHeartbeatService.updateHeartbeat();

            logger.debug("Monitoring scheduler execution started");

            monitorClaimService.cleanupExpiredLeases();

            List<Monitor> claimedMonitors = monitorClaimService.claimDueMonitors(batchSize);

            int enabledCount = monitorClaimService.getEnabledMonitorCount();
            int dueCount = monitorClaimService.getDueMonitorCount();

            workerHeartbeatService.recordPoll(enabledCount, dueCount);

            if (claimedMonitors.isEmpty()) {
                logger.debug("No due monitors to process - enabled: {}, due: {}", enabledCount, dueCount);
                return;
            }

            logger.info("MONITORING_CLAIMED_MONITORS - count: {}", claimedMonitors.size());
            workerHeartbeatService.recordClaim(claimedMonitors.size());

            @SuppressWarnings("unchecked")
            List<CompletableFuture<Void>> futures = (List<CompletableFuture<Void>>) (List<?>) claimedMonitors.stream()
                    .map(monitor -> CompletableFuture.runAsync(() -> processMonitor(monitor), monitoringTaskExecutor))
                    .toList();

            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

            logger.info("MONITORING_BATCH_COMPLETED - processed: {}", claimedMonitors.size());

        } catch (Exception e) {
            logger.error("MONITORING_SCHEDULER_ERROR", e);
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
            boolean success = !result.isFailure();
            if (!success) {
                totalChecksFailed++;
            }

            workerHeartbeatService.recordCheckCompleted(success);

            logger.debug("MONITORING_CHECK_COMPLETED - monitor_id: {}, result: {}, response_time_ms: {}",
                    monitor.getId(), result.getResult(), result.getResponseTimeMs());

        } catch (Exception e) {
            logger.error("MONITORING_CHECK_ERROR - monitor_id: {}", monitor.getId(), e);
            totalChecksFailed++;
            workerHeartbeatService.recordCheckCompleted(false);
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
