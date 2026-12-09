package com.uptimewatch.controller;

import com.uptimewatch.dto.ActivityEventResponse;
import com.uptimewatch.dto.ClearActivityResponse;
import com.uptimewatch.service.ActivityService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/activity")
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping
    public ResponseEntity<List<ActivityEventResponse>> getRecentActivity(
            @RequestParam(defaultValue = "20") int limit,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = getUserIdFromJwt(jwt);
        List<ActivityEventResponse> activities = activityService.getRecentActivity(userId, limit);
        return ResponseEntity.ok(activities);
    }

    @DeleteMapping
    public ResponseEntity<ClearActivityResponse> clearActivity(
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = getUserIdFromJwt(jwt);
        ClearActivityResponse response = activityService.clearUserActivity(userId);
        return ResponseEntity.ok(response);
    }

    private UUID getUserIdFromJwt(Jwt jwt) {
        return UUID.fromString(jwt.getClaimAsString("userId"));
    }
}
