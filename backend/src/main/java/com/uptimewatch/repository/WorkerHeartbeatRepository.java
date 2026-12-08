package com.uptimewatch.repository;

import com.uptimewatch.entity.WorkerHeartbeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface WorkerHeartbeatRepository extends JpaRepository<WorkerHeartbeat, UUID> {
    Optional<WorkerHeartbeat> findByWorkerId(String workerId);
}
