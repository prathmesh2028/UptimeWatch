package com.uptimewatch.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenDenylistTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    private TokenDenylist tokenDenylist;

    @BeforeEach
    void setUp() {
        tokenDenylist = new TokenDenylist(redisTemplate);
    }

    @Test
    void testRevokeToken() {
        String jwtId = "test-jwt-id";
        Instant expiration = Instant.now().plusSeconds(3600);
        
        tokenDenylist.revoke(jwtId, expiration);
        
        verify(redisTemplate).opsForValue();
        verify(redisTemplate.opsForValue()).set(anyString(), eq("revoked"), eq(3600L), any());
    }

    @Test
    void testIsRevokedTrue() {
        when(redisTemplate.hasKey(anyString())).thenReturn(true);
        
        assertTrue(tokenDenylist.isRevoked("test-jwt-id"));
        
        verify(redisTemplate).hasKey(anyString());
    }

    @Test
    void testIsRevokedFalse() {
        when(redisTemplate.hasKey(anyString())).thenReturn(false);
        
        assertFalse(tokenDenylist.isRevoked("nonexistent-jwt-id"));
        
        verify(redisTemplate).hasKey(anyString());
    }

    @Test
    void testCleanupExpiredTokens() {
        // Redis handles TTL automatically, so this just verifies the method runs
        tokenDenylist.cleanupExpiredTokens();
        
        // No exception should be thrown
        assertTrue(true);
    }
}
