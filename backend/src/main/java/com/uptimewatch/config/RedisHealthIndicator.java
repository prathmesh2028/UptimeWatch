package com.uptimewatch.config;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class RedisHealthIndicator {

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisHealthIndicator(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public Map<String, Object> getHealth() {
        Map<String, Object> health = new HashMap<>();
        try {
            String response = (String) redisTemplate.getConnectionFactory()
                    .getConnection()
                    .ping();

            if ("PONG".equals(response)) {
                health.put("status", "UP");
                health.put("redis", "Connected");
            } else {
                health.put("status", "DOWN");
                health.put("redis", "Unexpected response: " + response);
            }
        } catch (Exception e) {
            health.put("status", "DOWN");
            health.put("redis", "Connection failed");
            health.put("error", e.getMessage());
        }
        return health;
    }
}
