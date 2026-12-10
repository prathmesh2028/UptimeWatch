package com.uptimewatch.session;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Repository
public class RedisJwtSessionStore implements JwtSessionStore {

    private static final Logger logger = LoggerFactory.getLogger(RedisJwtSessionStore.class);
    private static final String SESSION_KEY_PREFIX = "uptimewatch:auth:session:v1:";

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    public RedisJwtSessionStore(RedisTemplate<String, Object> redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void createSession(JwtSession session) {
        String key = SESSION_KEY_PREFIX + session.getJti();
        long ttlSeconds = getTimeToLiveSeconds(session.getExpiresAt());

        redisTemplate.opsForValue().set(key, session, ttlSeconds, TimeUnit.SECONDS);
        logger.debug("Created Redis session: key={}, ttl={}s", key, ttlSeconds);
    }

    @Override
    public JwtSession getSessionByJti(String jti) {
        String key = SESSION_KEY_PREFIX + jti;
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value == null) {
                return null;
            }

            // Handle direct JwtSession instance
            if (value instanceof JwtSession) {
                return (JwtSession) value;
            }

            // Handle LinkedHashMap (when type info is missing)
            if (value instanceof Map) {
                return objectMapper.convertValue(value, JwtSession.class);
            }

            logger.warn("Unexpected value type from Redis: jti={}, type={}", jti, value.getClass().getName());
            return null;
        } catch (Exception e) {
            logger.error("Error retrieving session from Redis: jti={}", jti, e);
            throw new RuntimeException("Failed to retrieve session from Redis", e);
        }
    }

    @Override
    public boolean isSessionActive(String jti) {
        JwtSession session = getSessionByJti(jti);
        return session != null && session.isActive();
    }

    @Override
    public void deleteSession(String jti) {
        String key = SESSION_KEY_PREFIX + jti;
        Boolean deleted = redisTemplate.delete(key);
        logger.debug("Deleted Redis session: key={}, deleted={}", key, deleted);
    }

    @Override
    public long getTimeToLiveSeconds(Instant expiresAt) {
        Instant now = Instant.now();
        if (expiresAt.isBefore(now)) {
            return 0;
        }
        return Duration.between(now, expiresAt).getSeconds();
    }

    @Override
    public void deleteAllSessionsForUser(UUID userId) {
        List<String> jtis = getAllSessionJtisForUser(userId);
        if (!jtis.isEmpty()) {
            List<String> keys = jtis.stream()
                    .map(jti -> SESSION_KEY_PREFIX + jti)
                    .toList();
            Long deleted = redisTemplate.delete(keys);
            logger.debug("Deleted {} Redis sessions for user: userId={}", deleted, userId);
        }
    }

    @Override
    public List<String> getAllSessionJtisForUser(UUID userId) {
        List<String> jtis = new ArrayList<>();
        ScanOptions options = ScanOptions.scanOptions()
                .match(SESSION_KEY_PREFIX + "*")
                .count(100)
                .build();

        try (Cursor<String> cursor = redisTemplate.scan(options)) {
            while (cursor.hasNext()) {
                String key = cursor.next();
                Object value = redisTemplate.opsForValue().get(key);
                if (value != null) {
                    JwtSession session;
                    if (value instanceof JwtSession) {
                        session = (JwtSession) value;
                    } else if (value instanceof Map) {
                        session = objectMapper.convertValue(value, JwtSession.class);
                    } else {
                        continue;
                    }
                    if (userId.equals(session.getUserId())) {
                        jtis.add(session.getJti());
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Error scanning Redis sessions for user: userId={}", userId, e);
        }
        return jtis;
    }
}
