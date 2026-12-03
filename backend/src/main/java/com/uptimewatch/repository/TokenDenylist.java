package com.uptimewatch.repository;

import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class TokenDenylist {

    private final Map<String, Instant> revokedTokens = new ConcurrentHashMap<>();

    public void revoke(String jwtId, Instant expirationTime) {
        revokedTokens.put(jwtId, expirationTime);
    }

    public boolean isRevoked(String jwtId) {
        Instant expirationTime = revokedTokens.get(jwtId);
        if (expirationTime == null) {
            return false;
        }
        if (Instant.now().isAfter(expirationTime)) {
            revokedTokens.remove(jwtId);
            return false;
        }
        return true;
    }

    public void cleanupExpiredTokens() {
        Instant now = Instant.now();
        revokedTokens.entrySet().removeIf(entry -> now.isAfter(entry.getValue()));
    }
}
