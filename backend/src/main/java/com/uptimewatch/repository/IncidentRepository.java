package com.uptimewatch.repository;

import com.uptimewatch.entity.Incident;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, UUID> {

    Page<Incident> findByUserIdOrderByStartedAtDesc(UUID userId, Pageable pageable);

    Page<Incident> findByMonitorIdOrderByStartedAtDesc(UUID monitorId, Pageable pageable);

    Page<Incident> findByUserIdAndStatusOrderByStartedAtDesc(UUID userId, String status, Pageable pageable);

    Optional<Incident> findByMonitorIdAndStatus(UUID monitorId, String status);

    @Query("SELECT COUNT(i) FROM Incident i WHERE i.userId = :userId AND i.status = 'OPEN'")
    long countOpenByUserId(@Param("userId") UUID userId);

    @Query("SELECT i FROM Incident i WHERE i.monitorId = :monitorId AND i.status = 'OPEN'")
    Optional<Incident> findOpenByMonitorId(@Param("monitorId") UUID monitorId);
}
