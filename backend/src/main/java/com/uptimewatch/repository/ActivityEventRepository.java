package com.uptimewatch.repository;

import com.uptimewatch.entity.ActivityEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ActivityEventRepository extends JpaRepository<ActivityEvent, UUID> {

    @Query("SELECT a FROM ActivityEvent a WHERE a.userId = :userId ORDER BY a.createdAt DESC")
    List<ActivityEvent> findByUserIdOrderByCreatedAtDesc(@Param("userId") UUID userId);

    @Query("SELECT a FROM ActivityEvent a WHERE a.userId = :userId ORDER BY a.createdAt DESC LIMIT :limit")
    List<ActivityEvent> findRecentByUserId(@Param("userId") UUID userId, @Param("limit") int limit);

    @Modifying
    @Query("DELETE FROM ActivityEvent a WHERE a.userId = :userId")
    long deleteByUserId(@Param("userId") UUID userId);
}
