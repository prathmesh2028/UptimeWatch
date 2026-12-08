package com.uptimewatch.repository;

import com.uptimewatch.entity.MonitorCheck;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface MonitorCheckRepository extends JpaRepository<MonitorCheck, UUID> {

    Page<MonitorCheck> findByMonitorIdOrderByCheckedAtDesc(UUID monitorId, Pageable pageable);

    Page<MonitorCheck> findByUserIdOrderByCheckedAtDesc(UUID userId, Pageable pageable);

    boolean existsByCheckRunId(UUID checkRunId);

    @Query("SELECT COUNT(mc) FROM MonitorCheck mc WHERE mc.userId = :userId AND mc.checkedAt >= :since")
    long countByUserIdAndCheckedAtAfter(@Param("userId") UUID userId, @Param("since") LocalDateTime since);

    @Query("SELECT COUNT(mc) FROM MonitorCheck mc WHERE mc.userId = :userId AND mc.checkedAt >= :since AND mc.result = 'UP'")
    long countSuccessfulByUserIdAndCheckedAtAfter(@Param("userId") UUID userId, @Param("since") LocalDateTime since);

    @Query("SELECT AVG(mc.responseTimeMs) FROM MonitorCheck mc WHERE mc.userId = :userId AND mc.checkedAt >= :since AND mc.result = 'UP' AND mc.responseTimeMs IS NOT NULL")
    Long averageResponseTimeByUserIdAndCheckedAtAfter(@Param("userId") UUID userId, @Param("since") LocalDateTime since);

    @Query("SELECT mc FROM MonitorCheck mc WHERE mc.createdAt < :before ORDER BY mc.createdAt")
    List<MonitorCheck> findOldChecksBefore(@Param("before") LocalDateTime before, Pageable pageable);

    void deleteByCreatedAtBefore(LocalDateTime before);
}
