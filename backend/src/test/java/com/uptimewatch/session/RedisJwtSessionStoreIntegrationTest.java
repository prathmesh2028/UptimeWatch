package com.uptimewatch.session;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.RedisTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class RedisJwtSessionStoreIntegrationTest {

    @Container
    private static final GenericContainer<?> redisContainer = new GenericContainer<>(
            DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    private RedisTemplate<String, Object> redisTemplate;
    private RedisJwtSessionStore sessionStore;

    @BeforeEach
    void setUp() {
        String redisUrl = "redis://" + redisContainer.getHost() + ":" + redisContainer.getMappedPort(6379);

        org.springframework.data.redis.connection.RedisStandaloneConfiguration config =
                new org.springframework.data.redis.connection.RedisStandaloneConfiguration(
                        redisContainer.getHost(),
                        redisContainer.getMappedPort(6379)
                );

        org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory connectionFactory =
                new org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory(config);

        connectionFactory.afterPropertiesSet();

        redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(connectionFactory);
        redisTemplate.setKeySerializer(new org.springframework.data.redis.serializer.StringRedisSerializer());
        redisTemplate.setValueSerializer(new org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer());
        redisTemplate.afterPropertiesSet();

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        sessionStore = new RedisJwtSessionStore(redisTemplate, objectMapper);
    }

    @AfterEach
    void tearDown() {
        if (redisTemplate != null && redisTemplate.getConnectionFactory() != null) {
            redisTemplate.getConnectionFactory().getConnection().flushDb();
        }
    }

    @Test
    void testCreateSession() {
        String jti = UUID.randomUUID().toString();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(1800);

        JwtSession session = JwtSession.create(jti, userId, "test@example.com", "Test User", now, expiresAt);

        sessionStore.createSession(session);

        JwtSession retrieved = sessionStore.getSessionByJti(jti);
        assertNotNull(retrieved);
        assertEquals(jti, retrieved.getJti());
        assertEquals(userId, retrieved.getUserId());
        assertEquals("test@example.com", retrieved.getEmail());
        assertEquals("Test User", retrieved.getFullName());
    }

    @Test
    void testSessionIsActive() {
        String jti = UUID.randomUUID().toString();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(1800);

        JwtSession session = JwtSession.create(jti, userId, "test@example.com", "Test User", now, expiresAt);
        sessionStore.createSession(session);

        assertTrue(sessionStore.isSessionActive(jti));
    }

    @Test
    void testExpiredSessionIsNotActive() {
        String jti = UUID.randomUUID().toString();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();
        Instant expiresAt = now.minusSeconds(60);

        JwtSession session = JwtSession.create(jti, userId, "test@example.com", "Test User", now, expiresAt);
        sessionStore.createSession(session);

        assertFalse(sessionStore.isSessionActive(jti));
    }

    @Test
    void testDeleteSession() {
        String jti = UUID.randomUUID().toString();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(1800);

        JwtSession session = JwtSession.create(jti, userId, "test@example.com", "Test User", now, expiresAt);
        sessionStore.createSession(session);

        sessionStore.deleteSession(jti);

        JwtSession retrieved = sessionStore.getSessionByJti(jti);
        assertNull(retrieved);
    }

    @Test
    void testMultipleIndependentSessions() {
        String jti1 = UUID.randomUUID().toString();
        String jti2 = UUID.randomUUID().toString();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(1800);

        JwtSession session1 = JwtSession.create(jti1, userId, "test@example.com", "Test User", now, expiresAt);
        JwtSession session2 = JwtSession.create(jti2, userId, "test@example.com", "Test User", now, expiresAt);

        sessionStore.createSession(session1);
        sessionStore.createSession(session2);

        assertTrue(sessionStore.isSessionActive(jti1));
        assertTrue(sessionStore.isSessionActive(jti2));

        sessionStore.deleteSession(jti1);

        assertFalse(sessionStore.isSessionActive(jti1));
        assertTrue(sessionStore.isSessionActive(jti2));
    }

    @Test
    void testGetTimeToLiveSeconds() {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(1800);

        long ttl = sessionStore.getTimeToLiveSeconds(expiresAt);

        assertTrue(ttl > 1700 && ttl <= 1800, "TTL should be approximately 1800 seconds");
    }

    @Test
    void testGetTimeToLiveSecondsForExpired() {
        Instant now = Instant.now();
        Instant expiresAt = now.minusSeconds(60);

        long ttl = sessionStore.getTimeToLiveSeconds(expiresAt);

        assertEquals(0, ttl);
    }

    @Test
    void testSessionWithRevokedStatus() {
        String jti = UUID.randomUUID().toString();
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(1800);

        JwtSession session = new JwtSession(jti, userId, "test@example.com", "Test User", now, expiresAt, "REVOKED");
        sessionStore.createSession(session);

        assertFalse(sessionStore.isSessionActive(jti));
    }
}
