package com.uptimewatch.controller;

import com.uptimewatch.config.RedisHealthIndicator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final RedisHealthIndicator redisHealthIndicator;

    public HealthController(RedisHealthIndicator redisHealthIndicator) {
        this.redisHealthIndicator = redisHealthIndicator;
    }

    @GetMapping("/redis")
    public ResponseEntity<Map<String, Object>> redisHealth() {
        return ResponseEntity.ok(redisHealthIndicator.getHealth());
    }
}
