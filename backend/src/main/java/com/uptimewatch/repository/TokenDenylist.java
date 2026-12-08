package com.uptimewatch.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Repository
public class TokenDenylist {

    private static final Logger logger = LoggerFactory.getLogger(TokenDenylist.class);
    private static final String DENYLIST_KEY_PREFIX = "uptimewatch:auth:denylist:v1:";

    private final RedisTemplate<String, Object> redisTemplate;

    public TokenDenylist(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void revoke(String jwtId, Instant expirationTime) {
        String key = DENYLIST_KEY_PREFIX + jwtId;
        long ttlSeconds = getTimeToLiveSeconds(expirationTime);

        if (ttlSeconds > 0) {
            redisTemplate.opsForValue().set(key, "revoked", ttlSeconds, TimeUnit.SECONDS);
            logger.debug("Added token to Redis denylist: jwtId={}, ttl={}s", jwtId, ttlSeconds);
        }
    }

    public boolean isRevoked(String jwtId) {
        String key = DENYLIST_KEY_PREFIX + jwtId;
        Boolean exists = redisTemplate.hasKey(key);
        return Boolean.TRUE.equals(exists);
    }

    public void cleanupExpiredTokens() {
        // Redis automatically handles TTL expiration, no manual cleanup needed
        logger.debug("Redis handles automatic TTL expiration for denylist");
    }

    private long getTimeToLiveSeconds(Instant expirationTime) {
        Instant now = Instant.now();
        if (expirationTime.isBefore(now)) {
            return 0;
        }
        return Duration.between(now, expirationTime).getSeconds();
    }
}
