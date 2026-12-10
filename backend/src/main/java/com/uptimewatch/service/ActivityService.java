package com.uptimewatch.service;

import com.uptimewatch.dto.ActivityEventResponse;
import com.uptimewatch.dto.ClearActivityResponse;
import com.uptimewatch.entity.ActivityEvent;
import com.uptimewatch.repository.ActivityEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ActivityService {

    private final ActivityEventRepository activityEventRepository;

    public ActivityService(ActivityEventRepository activityEventRepository) {
        this.activityEventRepository = activityEventRepository;
    }

    @Transactional
    public void recordMonitorCreated(UUID userId, UUID monitorId, String monitorName) {
        ActivityEvent event = ActivityEvent.create(
                userId,
                monitorId,
                "MONITOR_CREATED",
                monitorName,
                "Added monitor: " + monitorName
        );
        activityEventRepository.save(event);
    }

    @Transactional
    public void recordMonitorUpdated(UUID userId, UUID monitorId, String monitorName) {
        ActivityEvent event = ActivityEvent.create(
                userId,
                monitorId,
                "MONITOR_UPDATED",
                monitorName,
                "Updated monitor: " + monitorName
        );
        activityEventRepository.save(event);
    }

    @Transactional
    public void recordMonitorDeleted(UUID userId, UUID monitorId, String monitorName) {
        ActivityEvent event = ActivityEvent.create(
                userId,
                monitorId,
                "MONITOR_DELETED",
                monitorName,
                "Deleted monitor: " + monitorName
        );
        activityEventRepository.save(event);
    }

    @Transactional
    public void recordMonitorDown(UUID userId, UUID monitorId, String monitorName) {
        ActivityEvent event = ActivityEvent.create(
                userId,
                monitorId,
                "MONITOR_DOWN",
                monitorName,
                monitorName + " is down"
        );
        activityEventRepository.save(event);
    }

    @Transactional
    public void recordMonitorRecovered(UUID userId, UUID monitorId, String monitorName) {
        ActivityEvent event = ActivityEvent.create(
                userId,
                monitorId,
                "MONITOR_RECOVERED",
                monitorName,
                monitorName + " has recovered"
        );
        activityEventRepository.save(event);
    }

    @Transactional
    public void logActivity(UUID userId, UUID monitorId, String eventType, String monitorNameSnapshot, String message) {
        ActivityEvent event = ActivityEvent.create(
                userId,
                monitorId,
                eventType,
                monitorNameSnapshot,
                message
        );
        activityEventRepository.save(event);
    }

    public List<ActivityEventResponse> getRecentActivity(UUID userId, int limit) {
        int actualLimit = Math.min(limit, 100);
        return activityEventRepository.findRecentByUserId(userId, actualLimit)
                .stream()
                .map(this::toActivityEventResponse)
                .collect(Collectors.toList());
    }

    private ActivityEventResponse toActivityEventResponse(ActivityEvent event) {
        return new ActivityEventResponse(
                event.getId(),
                event.getUserId(),
                event.getMonitorId(),
                event.getEventType(),
                event.getMonitorNameSnapshot(),
                event.getMessage(),
                event.getCreatedAt()
        );
    }

    @Transactional
    public ClearActivityResponse clearUserActivity(UUID userId) {
        try {
            // First count the activities to return accurate deletedCount
            List<ActivityEvent> activitiesToDelete = activityEventRepository.findByUserIdOrderByCreatedAtDesc(userId);
            long deletedCount = activitiesToDelete.size();

            // Delete all activities for the user
            activityEventRepository.deleteByUserId(userId);

            return new ClearActivityResponse("Activity history cleared successfully", deletedCount);
        } catch (Exception e) {
            throw new RuntimeException("Failed to clear user activity: " + e.getMessage(), e);
        }
    }
}
