package com.uptimewatch.security;

import com.uptimewatch.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private User testUser;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "jwtSecret", "dGVzdFNlY3JldEtleUZvclRlc3RpbmdQdXJwb3Nlc0FuZFN1Y2g=");
        ReflectionTestUtils.setField(jwtService, "jwtExpirationMs", 1800000L);

        testUser = User.create("Test User", "test@example.com", "$2a$10$encodedPasswordHash");
    }

    @Test
    void testGenerateToken() {
        String token = jwtService.generateToken(testUser);
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testValidateToken() {
        String token = jwtService.generateToken(testUser);
        assertTrue(jwtService.validateToken(token));
    }

    @Test
    void testValidateInvalidToken() {
        assertFalse(jwtService.validateToken("invalid.token.here"));
    }

    @Test
    void testExtractEmail() {
        String token = jwtService.generateToken(testUser);
        String email = jwtService.extractEmail(token);
        assertEquals("test@example.com", email);
    }

    @Test
    void testExtractUserId() {
        String token = jwtService.generateToken(testUser);
        String userId = jwtService.extractUserId(token);
        assertEquals(testUser.getId().toString(), userId);
    }

    @Test
    void testExtractJwtId() {
        String token = jwtService.generateToken(testUser);
        String jwtId = jwtService.extractJwtId(token);
        assertNotNull(jwtId);
        assertFalse(jwtId.isEmpty());
    }

    @Test
    void testTokenExpiration() {
        ReflectionTestUtils.setField(jwtService, "jwtExpirationMs", 100L);
        String token = jwtService.generateToken(testUser);

        try {
            Thread.sleep(150);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        assertTrue(jwtService.isTokenExpired(token));
    }
}
