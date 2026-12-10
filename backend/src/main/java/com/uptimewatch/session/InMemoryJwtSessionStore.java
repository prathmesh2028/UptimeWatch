package com.uptimewatch.session;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * IN-MEMORY FALLBACK FOR DEVELOPMENT ONLY
 *
 * WARNING: This implementation is NOT suitable for production.
 * Use RedisJwtSessionStore for production deployments.
 *
 * This fallback exists to allow development and testing when Redis is not available.
 * It uses a ConcurrentHashMap which is lost on application restart.
 *
 * To use this fallback (NOT RECOMMENDED):
 * Set spring.profiles.active=dev-no-redis
 *
 * To disable this fallback and enforce Redis:
 * Ensure spring.profiles.active does NOT include "dev-no-redis"
 */
@Repository
@ConditionalOnProperty(name = "app.session.storage", havingValue = "in-memory", matchIfMissing = false)
public class InMemoryJwtSessionStore implements JwtSessionStore {

    private static final Logger logger = LoggerFactory.getLogger(InMemoryJwtSessionStore.class);

    private final Map<String, JwtSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void createSession(JwtSession session) {
        sessions.put(session.getJti(), session);
        logger.warn("Using IN-MEMORY session store. This is NOT suitable for production!");
    }

    @Override
    public JwtSession getSessionByJti(String jti) {
        return sessions.get(jti);
    }

    @Override
    public boolean isSessionActive(String jti) {
        JwtSession session = sessions.get(jti);
        return session != null && session.isActive();
    }

    @Override
    public void deleteSession(String jti) {
        sessions.remove(jti);
    }

    @Override
    public long getTimeToLiveSeconds(Instant expiresAt) {
        Instant now = Instant.now();
        if (expiresAt.isBefore(now)) {
            return 0;
        }
        return java.time.Duration.between(now, expiresAt).getSeconds();
    }

    @Override
    public void deleteAllSessionsForUser(UUID userId) {
        sessions.entrySet().removeIf(entry -> {
            boolean shouldRemove = userId.equals(entry.getValue().getUserId());
            if (shouldRemove) {
                logger.warn("Deleting IN-MEMORY session for user: userId={}", userId);
            }
            return shouldRemove;
        });
    }

    @Override
    public List<String> getAllSessionJtisForUser(UUID userId) {
        return sessions.values().stream()
                .filter(session -> userId.equals(session.getUserId()))
                .map(JwtSession::getJti)
                .collect(Collectors.toList());
    }
}
