package com.uptimewatch.monitoring;

import com.uptimewatch.entity.Incident;
import com.uptimewatch.entity.Monitor;
import com.uptimewatch.repository.IncidentRepository;
import com.uptimewatch.repository.MonitorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class IncidentService {

    private static final Logger logger = LoggerFactory.getLogger(IncidentService.class);

    private final IncidentRepository incidentRepository;
    private final MonitorRepository monitorRepository;

    public IncidentService(IncidentRepository incidentRepository, MonitorRepository monitorRepository) {
        this.incidentRepository = incidentRepository;
        this.monitorRepository = monitorRepository;
    }

    @Transactional
    public Optional<Incident> createIncident(UUID monitorId, UUID userId, String reason, String errorMessage) {
        Optional<Incident> existingOpen = incidentRepository.findOpenByMonitorId(monitorId);
        if (existingOpen.isPresent()) {
            logger.debug("Incident already open for monitor: {}", monitorId);
            return existingOpen;
        }

        Monitor monitor = monitorRepository.findById(monitorId).orElse(null);
        String monitorName = monitor != null ? monitor.getName() : "Unknown";

        Incident incident = Incident.create(monitorId, userId, LocalDateTime.now(), reason, errorMessage);
        Incident saved = incidentRepository.save(incident);

        logger.info("Created incident for monitor: {}, reason: {}", monitorId, reason);
        return Optional.of(saved);
    }

    @Transactional
    public Optional<Incident> resolveIncident(UUID monitorId) {
        Optional<Incident> openIncident = incidentRepository.findOpenByMonitorId(monitorId);
        if (openIncident.isEmpty()) {
            logger.debug("No open incident to resolve for monitor: {}", monitorId);
            return Optional.empty();
        }

        Incident incident = openIncident.get();
        incident.setResolvedAt(LocalDateTime.now());
        incident.setIncidentStatus(IncidentStatus.RESOLVED);

        long durationMs = Duration.between(incident.getStartedAt(), incident.getResolvedAt()).toMillis();
        incident.setDurationMs(durationMs);

        Incident resolved = incidentRepository.save(incident);

        logger.info("Resolved incident for monitor: {}, duration: {}ms", monitorId, durationMs);
        return Optional.of(resolved);
    }

    public Optional<Incident> findOpenIncident(UUID monitorId) {
        return incidentRepository.findOpenByMonitorId(monitorId);
    }

    public long countOpenIncidents(UUID userId) {
        return incidentRepository.countOpenByUserId(userId);
    }
}
