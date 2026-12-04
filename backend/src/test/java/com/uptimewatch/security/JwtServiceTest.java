package com.uptimewatch.security;

import com.uptimewatch.entity.User;
import com.uptimewatch.session.JwtSessionStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    private JwtService jwtService;
    private User testUser;

    @Mock
    private JwtSessionStore sessionStore;

    @BeforeEach
    void setUp() {
        String jwtSecret = "dGVzdFNlY3JldEtleUZvclRlc3RpbmdQdXJwb3Nlc0FuZFN1Y2g=";
        long jwtExpirationMs = 1800000L;

        jwtService = new JwtService(sessionStore, jwtSecret, jwtExpirationMs);

        testUser = User.create("Test User", "test@example.com", "$2a$10$encodedPasswordHash");

        org.mockito.Mockito.lenient().doNothing().when(sessionStore).createSession(any());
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
        JwtService shortLivedService = new JwtService(sessionStore,
                "dGVzdFNlY3JldEtleUZvclRlc3RpbmdQdXJwb3Nlc0FuZFN1Y2g=", 100L);
        String token = shortLivedService.generateToken(testUser);

        try {
            Thread.sleep(150);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        assertTrue(shortLivedService.isTokenExpired(token));
    }
}
