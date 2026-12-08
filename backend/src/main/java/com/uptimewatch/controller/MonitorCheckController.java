package com.uptimewatch.controller;

import com.uptimewatch.dto.MonitorCheckResponse;
import com.uptimewatch.entity.MonitorCheck;
import com.uptimewatch.repository.MonitorCheckRepository;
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
@RequestMapping("/api/monitors")
public class MonitorCheckController {

    private final MonitorCheckRepository monitorCheckRepository;
    private final MonitorRepository monitorRepository;

    public MonitorCheckController(MonitorCheckRepository monitorCheckRepository,
                                 MonitorRepository monitorRepository) {
        this.monitorCheckRepository = monitorCheckRepository;
        this.monitorRepository = monitorRepository;
    }

    @GetMapping("/{monitorId}/checks")
    public ResponseEntity<List<MonitorCheckResponse>> getMonitorChecks(
            @PathVariable UUID monitorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = getUserIdFromJwt(jwt);

        monitorRepository.findByIdAndUserId(monitorId, userId)
                .orElseThrow(() -> new RuntimeException("Monitor not found"));

        int actualSize = Math.min(size, 100);
        Pageable pageable = PageRequest.of(page, actualSize, Sort.by(Sort.Direction.DESC, "checkedAt"));
        Page<MonitorCheck> checks = monitorCheckRepository.findByMonitorIdOrderByCheckedAtDesc(monitorId, pageable);

        List<MonitorCheckResponse> response = checks.stream()
                .map(this::toMonitorCheckResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    private MonitorCheckResponse toMonitorCheckResponse(MonitorCheck check) {
        return new MonitorCheckResponse(
                check.getId(),
                check.getMonitorId(),
                check.getUserId(),
                check.getCheckedAt(),
                check.getCompletedAt(),
                check.getResponseTimeMs(),
                check.getHttpStatusCode(),
                check.getResult(),
                check.getErrorCode(),
                check.getErrorMessage(),
                check.getCreatedAt()
        );
    }

    private UUID getUserIdFromJwt(Jwt jwt) {
        return UUID.fromString(jwt.getClaimAsString("userId"));
    }
}
