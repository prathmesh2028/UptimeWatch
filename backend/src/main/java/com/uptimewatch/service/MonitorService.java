package com.uptimewatch.service;

import com.uptimewatch.dto.MonitorRequest;
import com.uptimewatch.dto.MonitorResponse;
import com.uptimewatch.entity.Monitor;
import com.uptimewatch.exception.ResourceNotFoundException;
import com.uptimewatch.monitoring.MonitorStatus;
import com.uptimewatch.repository.MonitorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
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

        if (request.getCheckIntervalSeconds() != null) {
            monitor.setCheckIntervalSeconds(request.getCheckIntervalSeconds());
        }
        if (request.getTimeoutSeconds() != null) {
            monitor.setTimeoutSeconds(request.getTimeoutSeconds());
        }
        if (request.getExpectedStatusMin() != null) {
            monitor.setExpectedStatusMin(request.getExpectedStatusMin());
        }
        if (request.getExpectedStatusMax() != null) {
            monitor.setExpectedStatusMax(request.getExpectedStatusMax());
        }

        monitor.setNextCheckAt(LocalDateTime.now());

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

        if (request.getCheckIntervalSeconds() != null) {
            monitor.setCheckIntervalSeconds(request.getCheckIntervalSeconds());
        }
        if (request.getTimeoutSeconds() != null) {
            monitor.setTimeoutSeconds(request.getTimeoutSeconds());
        }
        if (request.getExpectedStatusMin() != null) {
            monitor.setExpectedStatusMin(request.getExpectedStatusMin());
        }
        if (request.getExpectedStatusMax() != null) {
            monitor.setExpectedStatusMax(request.getExpectedStatusMax());
        }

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

    @Transactional
    public MonitorResponse pauseMonitor(UUID userId, UUID monitorId) {
        Monitor monitor = monitorRepository.findByIdAndUserId(monitorId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found"));

        monitor.setEnabled(false);
        monitor.setMonitorStatus(MonitorStatus.PAUSED);
        monitor.setNextCheckAt(null);

        Monitor updatedMonitor = monitorRepository.save(monitor);

        return toMonitorResponse(updatedMonitor);
    }

    @Transactional
    public MonitorResponse resumeMonitor(UUID userId, UUID monitorId) {
        Monitor monitor = monitorRepository.findByIdAndUserId(monitorId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found"));

        monitor.setEnabled(true);
        monitor.setMonitorStatus(MonitorStatus.PENDING);
        monitor.setConsecutiveFailures(0);
        monitor.setConsecutiveSuccesses(0);
        monitor.setFirstFailureAt(null);
        monitor.setNextCheckAt(LocalDateTime.now());

        Monitor updatedMonitor = monitorRepository.save(monitor);

        return toMonitorResponse(updatedMonitor);
    }

    @Transactional
    public void triggerCheckNow(UUID userId, UUID monitorId) {
        Monitor monitor = monitorRepository.findByIdAndUserId(monitorId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Monitor not found"));

        if (!monitor.getEnabled()) {
            throw new IllegalStateException("Cannot trigger check on a paused monitor");
        }

        monitor.setNextCheckAt(LocalDateTime.now());
        monitorRepository.save(monitor);
    }

    private MonitorResponse toMonitorResponse(Monitor monitor) {
        return new MonitorResponse(
                monitor.getId(),
                monitor.getUserId(),
                monitor.getName(),
                monitor.getUrl(),
                monitor.getStatus(),
                monitor.getEnabled(),
                monitor.getCheckIntervalSeconds(),
                monitor.getTimeoutSeconds(),
                monitor.getExpectedStatusMin(),
                monitor.getExpectedStatusMax(),
                monitor.getLastCheckedAt(),
                monitor.getNextCheckAt(),
                monitor.getLastSuccessAt(),
                monitor.getLastResponseTimeMs(),
                monitor.getConsecutiveFailures(),
                monitor.getConsecutiveSuccesses(),
                monitor.getCreatedAt(),
                monitor.getUpdatedAt()
        );
    }
}
