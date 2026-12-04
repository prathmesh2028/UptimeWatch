package com.uptimewatch.security;

import com.uptimewatch.session.JwtSession;
import com.uptimewatch.session.JwtSessionStore;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtSessionValidationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtSessionValidationFilter.class);

    private final JwtService jwtService;
    private final JwtSessionStore sessionStore;
    private final CookieBearerTokenResolver cookieBearerTokenResolver;

    public JwtSessionValidationFilter(JwtService jwtService, JwtSessionStore sessionStore,
                                       CookieBearerTokenResolver cookieBearerTokenResolver) {
        this.jwtService = jwtService;
        this.sessionStore = sessionStore;
        this.cookieBearerTokenResolver = cookieBearerTokenResolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String token = cookieBearerTokenResolver.resolve(request);

        if (token != null && SecurityContextHolder.getContext().getAuthentication() != null) {
            try {
                String jwtId = jwtService.extractJwtId(token);
                String userId = jwtService.extractUserId(token);
                String email = jwtService.extractEmail(token);

                JwtSession session = sessionStore.getSessionByJti(jwtId);

                if (session == null) {
                    logger.warn("Redis session not found: jti={}", jwtId);
                    SecurityContextHolder.clearContext();
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("{\"message\":\"Session not found\"}");
                    return;
                }

                if (!session.isActive()) {
                    logger.warn("Redis session inactive or expired: jti={}", jwtId);
                    SecurityContextHolder.clearContext();
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("{\"message\":\"Session expired or revoked\"}");
                    return;
                }

                if (!session.getUserId().toString().equals(userId)) {
                    logger.warn("User ID mismatch in Redis session: jti={}, jwtUserId={}, sessionUserId={}",
                            jwtId, userId, session.getUserId());
                    SecurityContextHolder.clearContext();
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("{\"message\":\"Session identity mismatch\"}");
                    return;
                }

                if (!session.getEmail().equals(email)) {
                    logger.warn("Email mismatch in Redis session: jti={}, jwtEmail={}, sessionEmail={}",
                            jwtId, email, session.getEmail());
                    SecurityContextHolder.clearContext();
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("{\"message\":\"Session identity mismatch\"}");
                    return;
                }

                logger.debug("Redis session validated: jti={}, email={}", jwtId, email);

            } catch (Exception e) {
                logger.error("Error validating Redis session", e);
                SecurityContextHolder.clearContext();
                response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
                response.getWriter().write("{\"message\":\"Authentication service temporarily unavailable\"}");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
