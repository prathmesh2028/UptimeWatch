package com.uptimewatch.service;

import com.uptimewatch.dto.MonitorRequest;
import com.uptimewatch.dto.MonitorResponse;
import com.uptimewatch.entity.Monitor;
import com.uptimewatch.exception.ResourceNotFoundException;
import com.uptimewatch.repository.MonitorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class MonitorService {

    private final MonitorRepository monitorRepository;
    private final ActivityService activityService;

    public MonitorService(MonitorRepository monitorRepository, ActivityService activityService) {
        this.monitorRepository = monitorRepository;
        this.activityService = activityService;
    }

    @Transactional
    public MonitorResponse createMonitor(UUID userId, MonitorRequest request) {
        String normalizedUrl = request.getUrl().toLowerCase().trim();

        if (monitorRepository.existsByUserIdAndNormalizedUrl(userId, normalizedUrl)) {
            throw new IllegalArgumentException("A monitor with this URL already exists");
        }

        Monitor monitor = Monitor.create(userId, request.getName().trim(), request.getUrl().trim());
        Monitor savedMonitor = monitorRepository.save(monitor);

        activityService.recordMonitorCreated(userId, savedMonitor.getId(), savedMonitor.getName());

        return toMonitorResponse(savedMonitor);
    }

    public List<MonitorResponse> getMonitors(UUID userId) {
        return monitorRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toMonitorResponse)
                .collect(Collectors.toList());
    }

    public MonitorResponse getMonitorById(UUID userId, UUID monitorId) {
        Monitor monitor = monitorRepository.findByIdAndUserId(monitorId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found"));
        return toMonitorResponse(monitor);
    }

    @Transactional
    public MonitorResponse updateMonitor(UUID userId, UUID monitorId, MonitorRequest request) {
        Monitor monitor = monitorRepository.findByIdAndUserId(monitorId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found"));

        String normalizedUrl = request.getUrl().toLowerCase().trim();

        if (monitorRepository.existsByUserIdAndNormalizedUrlAndIdNot(userId, normalizedUrl, monitorId)) {
            throw new IllegalArgumentException("A monitor with this URL already exists");
        }

        monitor.setName(request.getName().trim());
        monitor.setUrl(request.getUrl().trim());
        monitor.setNormalizedUrl(normalizedUrl);

        Monitor updatedMonitor = monitorRepository.save(monitor);

        activityService.recordMonitorUpdated(userId, updatedMonitor.getId(), updatedMonitor.getName());

        return toMonitorResponse(updatedMonitor);
    }

    @Transactional
    public void deleteMonitor(UUID userId, UUID monitorId) {
        Monitor monitor = monitorRepository.findByIdAndUserId(monitorId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found"));

        String monitorName = monitor.getName();

        monitorRepository.deleteByIdAndUserId(monitorId, userId);

        activityService.recordMonitorDeleted(userId, monitorId, monitorName);
    }

    private MonitorResponse toMonitorResponse(Monitor monitor) {
        return new MonitorResponse(
                monitor.getId(),
                monitor.getUserId(),
                monitor.getName(),
                monitor.getUrl(),
                monitor.getStatus(),
                monitor.getCreatedAt(),
                monitor.getUpdatedAt()
        );
    }
}
