package com.uptimewatch.repository;

import com.uptimewatch.entity.Monitor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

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
}
