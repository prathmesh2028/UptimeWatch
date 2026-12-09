package com.uptimewatch.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "worker_heartbeat", schema = "uptimewatch")
public class WorkerHeartbeat {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "worker_id", nullable = false, unique = true)
    private String workerId;

    @Column(name = "instance_id", nullable = false)
    private String instanceId;

    @Column(name = "status", nullable = false)
    private String status = "STARTING";

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "last_heartbeat_at", nullable = false)
    private Instant lastHeartbeatAt;

    @Column(name = "last_poll_at")
    private Instant lastPollAt;

    @Column(name = "last_claimed_at")
    private Instant lastClaimedAt;

    @Column(name = "last_check_completed_at")
    private Instant lastCheckCompletedAt;

    @Column(name = "total_checks_completed")
    private Long totalChecksCompleted = 0L;

    @Column(name = "total_checks_failed")
    private Long totalChecksFailed = 0L;

    @Column(name = "enabled_monitors_count")
    private Integer enabledMonitorsCount = 0;

    @Column(name = "due_monitors_count")
    private Integer dueMonitorsCount = 0;

    @Column(name = "leased_monitors_count")
    private Integer leasedMonitorsCount = 0;

    @Column(name = "created_at", updatable = false, nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public WorkerHeartbeat() {
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public static WorkerHeartbeat create(String workerId, String instanceId) {
        Instant now = Instant.now();
        WorkerHeartbeat heartbeat = new WorkerHeartbeat();
        heartbeat.setWorkerId(workerId);
        heartbeat.setInstanceId(instanceId);
        heartbeat.setStatus("STARTING");
        heartbeat.setStartedAt(now);
        heartbeat.setLastHeartbeatAt(now);
        return heartbeat;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getWorkerId() {
        return workerId;
    }

    public void setWorkerId(String workerId) {
        this.workerId = workerId;
    }

    public String getInstanceId() {
        return instanceId;
    }

    public void setInstanceId(String instanceId) {
        this.instanceId = instanceId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getLastHeartbeatAt() {
        return lastHeartbeatAt;
    }

    public void setLastHeartbeatAt(Instant lastHeartbeatAt) {
        this.lastHeartbeatAt = lastHeartbeatAt;
    }

    public Instant getLastPollAt() {
        return lastPollAt;
    }

    public void setLastPollAt(Instant lastPollAt) {
        this.lastPollAt = lastPollAt;
    }

    public Instant getLastClaimedAt() {
        return lastClaimedAt;
    }

    public void setLastClaimedAt(Instant lastClaimedAt) {
        this.lastClaimedAt = lastClaimedAt;
    }

    public Instant getLastCheckCompletedAt() {
        return lastCheckCompletedAt;
    }

    public void setLastCheckCompletedAt(Instant lastCheckCompletedAt) {
        this.lastCheckCompletedAt = lastCheckCompletedAt;
    }

    public Long getTotalChecksCompleted() {
        return totalChecksCompleted;
    }

    public void setTotalChecksCompleted(Long totalChecksCompleted) {
        this.totalChecksCompleted = totalChecksCompleted;
    }

    public Long getTotalChecksFailed() {
        return totalChecksFailed;
    }

    public void setTotalChecksFailed(Long totalChecksFailed) {
        this.totalChecksFailed = totalChecksFailed;
    }

    public Integer getEnabledMonitorsCount() {
        return enabledMonitorsCount;
    }

    public void setEnabledMonitorsCount(Integer enabledMonitorsCount) {
        this.enabledMonitorsCount = enabledMonitorsCount;
    }

    public Integer getDueMonitorsCount() {
        return dueMonitorsCount;
    }

    public void setDueMonitorsCount(Integer dueMonitorsCount) {
        this.dueMonitorsCount = dueMonitorsCount;
    }

    public Integer getLeasedMonitorsCount() {
        return leasedMonitorsCount;
    }

    public void setLeasedMonitorsCount(Integer leasedMonitorsCount) {
        this.leasedMonitorsCount = leasedMonitorsCount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
