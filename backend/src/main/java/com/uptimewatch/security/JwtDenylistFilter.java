package com.uptimewatch.security;

import com.uptimewatch.repository.TokenDenylist;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtDenylistFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final TokenDenylist tokenDenylist;
    private final CookieBearerTokenResolver cookieBearerTokenResolver;

    public JwtDenylistFilter(JwtService jwtService, TokenDenylist tokenDenylist, CookieBearerTokenResolver cookieBearerTokenResolver) {
        this.jwtService = jwtService;
        this.tokenDenylist = tokenDenylist;
        this.cookieBearerTokenResolver = cookieBearerTokenResolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String token = cookieBearerTokenResolver.resolve(request);

        if (token != null && SecurityContextHolder.getContext().getAuthentication() != null) {
            String jwtId = jwtService.extractJwtId(token);
            if (tokenDenylist.isRevoked(jwtId)) {
                SecurityContextHolder.clearContext();
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"message\":\"Token has been revoked\"}");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
