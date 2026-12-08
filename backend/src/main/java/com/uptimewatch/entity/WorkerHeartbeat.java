package com.uptimewatch.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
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
    private LocalDateTime startedAt;

    @Column(name = "last_heartbeat_at", nullable = false)
    private LocalDateTime lastHeartbeatAt;

    @Column(name = "last_poll_at")
    private LocalDateTime lastPollAt;

    @Column(name = "last_claimed_at")
    private LocalDateTime lastClaimedAt;

    @Column(name = "last_check_completed_at")
    private LocalDateTime lastCheckCompletedAt;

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
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public WorkerHeartbeat() {
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public static WorkerHeartbeat create(String workerId, String instanceId) {
        LocalDateTime now = LocalDateTime.now();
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

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getLastHeartbeatAt() {
        return lastHeartbeatAt;
    }

    public void setLastHeartbeatAt(LocalDateTime lastHeartbeatAt) {
        this.lastHeartbeatAt = lastHeartbeatAt;
    }

    public LocalDateTime getLastPollAt() {
        return lastPollAt;
    }

    public void setLastPollAt(LocalDateTime lastPollAt) {
        this.lastPollAt = lastPollAt;
    }

    public LocalDateTime getLastClaimedAt() {
        return lastClaimedAt;
    }

    public void setLastClaimedAt(LocalDateTime lastClaimedAt) {
        this.lastClaimedAt = lastClaimedAt;
    }

    public LocalDateTime getLastCheckCompletedAt() {
        return lastCheckCompletedAt;
    }

    public void setLastCheckCompletedAt(LocalDateTime lastCheckCompletedAt) {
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
