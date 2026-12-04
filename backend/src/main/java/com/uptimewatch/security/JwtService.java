package com.uptimewatch.security;

import com.uptimewatch.entity.User;
import com.uptimewatch.session.JwtSession;
import com.uptimewatch.session.JwtSessionStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private static final Logger logger = LoggerFactory.getLogger(JwtService.class);

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration:1800000}")
    private long jwtExpirationMs;

    private final JwtSessionStore sessionStore;

    public JwtService(JwtSessionStore sessionStore,
                      @Value("${jwt.secret}") String jwtSecret,
                      @Value("${jwt.expiration:1800000}") long jwtExpirationMs) {
        this.sessionStore = sessionStore;
        this.jwtSecret = jwtSecret;
        this.jwtExpirationMs = jwtExpirationMs;
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = Base64.getDecoder().decode(jwtSecret);
        return new SecretKeySpec(keyBytes, 0, keyBytes.length, "HmacSHA256");
    }

    public String getJwtSecret() {
        return jwtSecret;
    }

    public String generateToken(User user) {
        Instant now = Instant.now();
        Instant expiration = now.plus(jwtExpirationMs, ChronoUnit.MILLIS);
        String jti = UUID.randomUUID().toString();

        String token = Jwts.builder()
                .id(jti)
                .subject(user.getEmail())
                .claim("userId", user.getId().toString())
                .issuer("uptimewatch-api")
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(getSigningKey())
                .compact();

        JwtSession session = JwtSession.create(
                jti,
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                now,
                expiration
        );

        try {
            sessionStore.createSession(session);
            logger.debug("Created Redis session for user: email={}, jti={}", user.getEmail(), jti);
        } catch (Exception e) {
            logger.error("Failed to create Redis session for user: email={}", user.getEmail(), e);
            throw new RuntimeException("Failed to create session. Authentication service unavailable.", e);
        }

        return token;
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .requireIssuer("uptimewatch-api")
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String extractEmail(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public String extractUserId(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("userId", String.class);
    }

    public String extractJwtId(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getId();
    }

    public Instant extractExpiration(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getExpiration()
                .toInstant();
    }

    public boolean isTokenExpired(String token) {
        try {
            return extractExpiration(token).isBefore(Instant.now());
        } catch (Exception e) {
            return true;
        }
    }
}
