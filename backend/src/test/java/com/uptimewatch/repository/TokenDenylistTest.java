package com.uptimewatch.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class TokenDenylistTest {

    private TokenDenylist tokenDenylist;

    @BeforeEach
    void setUp() {
        tokenDenylist = new TokenDenylist();
    }

    @Test
    void testRevokeToken() {
        String jwtId = "test-jwt-id";
        Instant expiration = Instant.now().plusSeconds(3600);
        tokenDenylist.revoke(jwtId, expiration);
        assertTrue(tokenDenylist.isRevoked(jwtId));
    }

    @Test
    void testIsRevokedFalse() {
        assertFalse(tokenDenylist.isRevoked("nonexistent-jwt-id"));
    }

    @Test
    void testExpiredTokenCleanup() {
        String jwtId = "test-jwt-id";
        Instant pastExpiration = Instant.now().minusSeconds(3600);
        tokenDenylist.revoke(jwtId, pastExpiration);

        tokenDenylist.cleanupExpiredTokens();
        assertFalse(tokenDenylist.isRevoked(jwtId));
    }

    @Test
    void testNonExpiredTokenNotCleaned() {
        String jwtId = "test-jwt-id";
        Instant futureExpiration = Instant.now().plusSeconds(3600);
        tokenDenylist.revoke(jwtId, futureExpiration);

        tokenDenylist.cleanupExpiredTokens();
        assertTrue(tokenDenylist.isRevoked(jwtId));
    }
}
