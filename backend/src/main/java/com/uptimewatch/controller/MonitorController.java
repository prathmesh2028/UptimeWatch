package com.uptimewatch.controller;

import com.uptimewatch.dto.MonitorRequest;
import com.uptimewatch.dto.MonitorResponse;
import com.uptimewatch.service.MonitorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/monitors")
public class MonitorController {

    private final MonitorService monitorService;

    public MonitorController(MonitorService monitorService) {
        this.monitorService = monitorService;
    }

    @PostMapping
    public ResponseEntity<MonitorResponse> createMonitor(
            @Valid @RequestBody MonitorRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = getUserIdFromJwt(jwt);
        MonitorResponse response = monitorService.createMonitor(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<MonitorResponse>> getMonitors(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = getUserIdFromJwt(jwt);
        List<MonitorResponse> monitors = monitorService.getMonitors(userId);
        return ResponseEntity.ok(monitors);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MonitorResponse> getMonitorById(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = getUserIdFromJwt(jwt);
        MonitorResponse monitor = monitorService.getMonitorById(userId, id);
        return ResponseEntity.ok(monitor);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MonitorResponse> updateMonitor(
            @PathVariable UUID id,
            @Valid @RequestBody MonitorRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = getUserIdFromJwt(jwt);
        MonitorResponse monitor = monitorService.updateMonitor(userId, id, request);
        return ResponseEntity.ok(monitor);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMonitor(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = getUserIdFromJwt(jwt);
        monitorService.deleteMonitor(userId, id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/pause")
    public ResponseEntity<MonitorResponse> pauseMonitor(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = getUserIdFromJwt(jwt);
        MonitorResponse monitor = monitorService.pauseMonitor(userId, id);
        return ResponseEntity.ok(monitor);
    }

    @PatchMapping("/{id}/resume")
    public ResponseEntity<MonitorResponse> resumeMonitor(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = getUserIdFromJwt(jwt);
        MonitorResponse monitor = monitorService.resumeMonitor(userId, id);
        return ResponseEntity.ok(monitor);
    }

    @PostMapping("/{id}/check-now")
    public ResponseEntity<Map<String, String>> triggerCheckNow(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = getUserIdFromJwt(jwt);
        monitorService.triggerCheckNow(userId, id);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Check scheduled");
        return ResponseEntity.accepted().body(response);
    }

    private UUID getUserIdFromJwt(Jwt jwt) {
        return UUID.fromString(jwt.getClaimAsString("userId"));
    }
}
