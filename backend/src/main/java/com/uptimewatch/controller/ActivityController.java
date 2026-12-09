package com.uptimewatch.controller;

import com.uptimewatch.dto.ActivityEventResponse;
import com.uptimewatch.dto.ClearActivityResponse;
import com.uptimewatch.service.ActivityService;
import org.springframework.http.HttpStatus;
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
    public ResponseEntity<?> getRecentActivity(
            @RequestParam(defaultValue = "20") int limit,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            UUID userId = getUserIdFromJwt(jwt);
            List<ActivityEventResponse> activities = activityService.getRecentActivity(userId, limit);
            return ResponseEntity.ok(activities);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to get recent activity: " + e.getMessage()));
        }
    }

    @DeleteMapping
    public ResponseEntity<?> clearActivity(
            @AuthenticationPrincipal Jwt jwt) {
        try {
            UUID userId = getUserIdFromJwt(jwt);
            ClearActivityResponse response = activityService.clearUserActivity(userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to clear activity: " + e.getMessage()));
        }
    }

    private UUID getUserIdFromJwt(Jwt jwt) {
        if (jwt == null) {
            throw new IllegalArgumentException("JWT token is null");
        }
        String userIdStr = jwt.getClaimAsString("userId");
        if (userIdStr == null || userIdStr.isEmpty()) {
            throw new IllegalArgumentException("userId claim is missing from JWT token");
        }
        return UUID.fromString(userIdStr);
    }

    private static class ErrorResponse {
        private final String message;

        public ErrorResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }
}
