package com.uptimewatch.session;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface JwtSessionStore {

    void createSession(JwtSession session);

    JwtSession getSessionByJti(String jti);

    boolean isSessionActive(String jti);

    void deleteSession(String jti);

    long getTimeToLiveSeconds(Instant expiresAt);

    void deleteAllSessionsForUser(UUID userId);

    List<String> getAllSessionJtisForUser(UUID userId);
}
