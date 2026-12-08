package com.uptimewatch.controller;

import com.uptimewatch.dto.IncidentResponse;
import com.uptimewatch.entity.Incident;
import com.uptimewatch.entity.Monitor;
import com.uptimewatch.repository.IncidentRepository;
import com.uptimewatch.repository.MonitorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentRepository incidentRepository;
    private final MonitorRepository monitorRepository;

    public IncidentController(IncidentRepository incidentRepository,
                             MonitorRepository monitorRepository) {
        this.incidentRepository = incidentRepository;
        this.monitorRepository = monitorRepository;
    }

    @GetMapping
    public ResponseEntity<List<IncidentResponse>> getIncidents(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = getUserIdFromJwt(jwt);

        int actualSize = Math.min(size, 100);
        Pageable pageable = PageRequest.of(page, actualSize, Sort.by(Sort.Direction.DESC, "startedAt"));

        Page<Incident> incidents;
        if (status != null && !status.isEmpty()) {
            incidents = incidentRepository.findByUserIdAndStatusOrderByStartedAtDesc(userId, status, pageable);
        } else {
            incidents = incidentRepository.findByUserIdOrderByStartedAtDesc(userId, pageable);
        }

        List<IncidentResponse> response = incidents.stream()
                .map(this::toIncidentResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{incidentId}")
    public ResponseEntity<IncidentResponse> getIncidentById(
            @PathVariable UUID incidentId,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = getUserIdFromJwt(jwt);

        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new RuntimeException("Incident not found"));

        if (!incident.getUserId().equals(userId)) {
            throw new RuntimeException("Incident not found");
        }

        return ResponseEntity.ok(toIncidentResponse(incident));
    }

    @GetMapping("/monitors/{monitorId}")
    public ResponseEntity<List<IncidentResponse>> getIncidentsByMonitor(
            @PathVariable UUID monitorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = getUserIdFromJwt(jwt);

        monitorRepository.findByIdAndUserId(monitorId, userId)
                .orElseThrow(() -> new RuntimeException("Monitor not found"));

        int actualSize = Math.min(size, 100);
        Pageable pageable = PageRequest.of(page, actualSize, Sort.by(Sort.Direction.DESC, "startedAt"));
        Page<Incident> incidents = incidentRepository.findByMonitorIdOrderByStartedAtDesc(monitorId, pageable);

        List<IncidentResponse> response = incidents.stream()
                .map(this::toIncidentResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    private IncidentResponse toIncidentResponse(Incident incident) {
        Monitor monitor = monitorRepository.findById(incident.getMonitorId()).orElse(null);
        String monitorName = monitor != null ? monitor.getName() : "Unknown";

        return new IncidentResponse(
                incident.getId(),
                incident.getMonitorId(),
                monitorName,
                incident.getUserId(),
                incident.getStatus(),
                incident.getStartedAt(),
                incident.getResolvedAt(),
                incident.getDurationMs(),
                incident.getReason(),
                incident.getLastErrorMessage(),
                incident.getCreatedAt(),
                incident.getUpdatedAt()
        );
    }

    private UUID getUserIdFromJwt(Jwt jwt) {
        return UUID.fromString(jwt.getClaimAsString("userId"));
    }
}
