package com.uptimewatch.monitoring;

import com.uptimewatch.entity.WorkerHeartbeat;
import com.uptimewatch.repository.WorkerHeartbeatRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class WorkerHeartbeatService {

    private static final Logger logger = LoggerFactory.getLogger(WorkerHeartbeatService.class);

    private final WorkerHeartbeatRepository workerHeartbeatRepository;
    private final String workerId;
    private final String instanceId;

    public WorkerHeartbeatService(WorkerHeartbeatRepository workerHeartbeatRepository,
                                   @Value("${monitoring.worker.id:worker-${random.uuid}}") String workerId,
                                   @Value("${monitoring.worker.instance-id:${random.uuid}}") String instanceId) {
        this.workerHeartbeatRepository = workerHeartbeatRepository;
        this.workerId = workerId;
        this.instanceId = instanceId;
    }

    @Transactional
    public void initializeWorker() {
        WorkerHeartbeat heartbeat = workerHeartbeatRepository.findByWorkerId(workerId)
                .orElseGet(() -> {
                    logger.info("MONITORING_WORKER_STARTED - worker_id: {}, instance_id: {}", workerId, instanceId);
                    return WorkerHeartbeat.create(workerId, instanceId);
                });

        heartbeat.setStatus("RUNNING");
        heartbeat.setLastHeartbeatAt(LocalDateTime.now());
        workerHeartbeatRepository.save(heartbeat);

        logger.info("MONITORING_SCHEDULER_INITIALIZED - worker_id: {}", workerId);
    }

    @Transactional
    public void updateHeartbeat() {
        WorkerHeartbeat heartbeat = workerHeartbeatRepository.findByWorkerId(workerId)
                .orElseThrow(() -> new IllegalStateException("Worker heartbeat not found"));

        heartbeat.setLastHeartbeatAt(LocalDateTime.now());
        workerHeartbeatRepository.save(heartbeat);
    }

    @Transactional
    public void recordPoll(int enabledMonitors, int dueMonitors) {
        WorkerHeartbeat heartbeat = workerHeartbeatRepository.findByWorkerId(workerId)
                .orElseThrow(() -> new IllegalStateException("Worker heartbeat not found"));

        heartbeat.setLastPollAt(LocalDateTime.now());
        heartbeat.setEnabledMonitorsCount(enabledMonitors);
        heartbeat.setDueMonitorsCount(dueMonitors);
        workerHeartbeatRepository.save(heartbeat);
    }

    @Transactional
    public void recordClaim(int leasedCount) {
        WorkerHeartbeat heartbeat = workerHeartbeatRepository.findByWorkerId(workerId)
                .orElseThrow(() -> new IllegalStateException("Worker heartbeat not found"));

        heartbeat.setLastClaimedAt(LocalDateTime.now());
        heartbeat.setLeasedMonitorsCount(leasedCount);
        workerHeartbeatRepository.save(heartbeat);
    }

    @Transactional
    public void recordCheckCompleted(boolean success) {
        WorkerHeartbeat heartbeat = workerHeartbeatRepository.findByWorkerId(workerId)
                .orElseThrow(() -> new IllegalStateException("Worker heartbeat not found"));

        heartbeat.setLastCheckCompletedAt(LocalDateTime.now());
        heartbeat.setTotalChecksCompleted(heartbeat.getTotalChecksCompleted() + 1);
        if (!success) {
            heartbeat.setTotalChecksFailed(heartbeat.getTotalChecksFailed() + 1);
        }
        workerHeartbeatRepository.save(heartbeat);
    }

    @Transactional
    public void shutdownWorker() {
        WorkerHeartbeat heartbeat = workerHeartbeatRepository.findByWorkerId(workerId)
                .orElseThrow(() -> new IllegalStateException("Worker heartbeat not found"));

        heartbeat.setStatus("STOPPED");
        heartbeat.setLastHeartbeatAt(LocalDateTime.now());
        workerHeartbeatRepository.save(heartbeat);

        logger.info("MONITORING_WORKER_STOPPED - worker_id: {}", workerId);
    }

    public String getWorkerId() {
        return workerId;
    }

    public String getInstanceId() {
        return instanceId;
    }
}
