package com.uptimewatch.repository;

import com.uptimewatch.entity.Monitor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MonitorRepository extends JpaRepository<Monitor, UUID> {
    List<Monitor> findByUserIdOrderByCreatedAtDesc(UUID userId);

    Optional<Monitor> findByIdAndUserId(UUID id, UUID userId);

    boolean existsByUserIdAndNormalizedUrl(UUID userId, String normalizedUrl);

    boolean existsByUserIdAndNormalizedUrlAndIdNot(UUID userId, String normalizedUrl, UUID id);

    void deleteByIdAndUserId(UUID id, UUID userId);

    @Query("SELECT m FROM Monitor m WHERE m.enabled = true AND m.nextCheckAt <= :now ORDER BY m.nextCheckAt")
    List<Monitor> findDueMonitors(@Param("now") LocalDateTime now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM Monitor m WHERE m.id = :id")
    Optional<Monitor> findByIdWithLock(@Param("id") UUID id);

    @Query(value = "SELECT * FROM uptimewatch.monitors WHERE enabled = true AND next_check_at <= :now AND (check_lease_until IS NULL OR check_lease_until < :now) ORDER BY next_check_at FOR UPDATE SKIP LOCKED", nativeQuery = true)
    List<Monitor> findDueMonitorsWithLock(@Param("now") LocalDateTime now);

    @Query("SELECT m FROM Monitor m WHERE m.userId = :userId")
    List<Monitor> findByUserId(@Param("userId") UUID userId);

    @Query("SELECT COUNT(m) FROM Monitor m WHERE m.userId = :userId")
    long countByUserId(@Param("userId") UUID userId);

    @Query("SELECT COUNT(m) FROM Monitor m WHERE m.userId = :userId AND m.status = :status")
    long countByUserIdAndStatus(@Param("userId") UUID userId, @Param("status") String status);

    @Query("SELECT m FROM Monitor m WHERE m.userId = :userId AND m.enabled = true")
    List<Monitor> findEnabledByUserId(@Param("userId") UUID userId);

    @Query("SELECT COUNT(m) FROM Monitor m WHERE m.enabled = true")
    long countEnabledMonitors();

    @Query("SELECT COUNT(m) FROM Monitor m WHERE m.enabled = true AND m.nextCheckAt <= :now AND (m.checkLeaseUntil IS NULL OR m.checkLeaseUntil < :now)")
    long countDueMonitors(@Param("now") LocalDateTime now);
}
