package com.uptimewatch.controller;

import com.uptimewatch.dto.AuthResponse;
import com.uptimewatch.dto.LoginRequest;
import com.uptimewatch.dto.MeResponse;
import com.uptimewatch.dto.RegisterRequest;
import com.uptimewatch.dto.UserResponse;
import com.uptimewatch.entity.User;
import com.uptimewatch.repository.UserStore;
import com.uptimewatch.security.CookieBearerTokenResolver;
import com.uptimewatch.security.JwtService;
import com.uptimewatch.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String AUTH_COOKIE_NAME = "UPTIMEWATCH_ACCESS_TOKEN";

    private final AuthService authService;
    private final JwtService jwtService;
    private final CookieBearerTokenResolver cookieBearerTokenResolver;
    private final UserStore userStore;
    private final boolean cookieSecure;
    private final String cookieSameSite;
    private final long jwtExpirationMs;

    public AuthController(AuthService authService, JwtService jwtService, CookieBearerTokenResolver cookieBearerTokenResolver,
                          UserStore userStore,
                          @Value("${app.auth.cookie.secure:false}") boolean cookieSecure,
                          @Value("${app.auth.cookie.same-site:Lax}") String cookieSameSite,
                          @Value("${jwt.expiration:1800000}") long jwtExpirationMs) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.cookieBearerTokenResolver = cookieBearerTokenResolver;
        this.userStore = userStore;
        this.cookieSecure = cookieSecure;
        this.cookieSameSite = cookieSameSite;
        this.jwtExpirationMs = jwtExpirationMs;

        // SameSite=None is only honored by browsers over HTTPS.
        if ("None".equalsIgnoreCase(cookieSameSite) && !cookieSecure) {
            throw new IllegalStateException(
                    "app.auth.cookie.same-site=None requires app.auth.cookie.secure=true (HTTPS)");
        }
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletResponse response) {

        UserResponse userResponse = authService.register(request);
        setAuthCookie(response, userResponse.getEmail());

        AuthResponse authResponse = new AuthResponse("Account created successfully", userResponse);
        return ResponseEntity.status(HttpStatus.CREATED).body(authResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response) {

        UserResponse userResponse = authService.login(request);
        setAuthCookie(response, userResponse.getEmail());

        AuthResponse authResponse = new AuthResponse("Login successful", userResponse);
        return ResponseEntity.ok(authResponse);
    }

    @GetMapping("/me")
    public ResponseEntity<MeResponse> getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        String email = jwt.getSubject();
        UserResponse userResponse = authService.getCurrentUser(email);
        MeResponse meResponse = new MeResponse(true, userResponse);
        return ResponseEntity.ok(meResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
            HttpServletResponse response,
            @AuthenticationPrincipal Jwt jwt) {

        if (jwt != null) {
            String jwtId = jwt.getId();
            Instant expiration = jwt.getExpiresAt() != null ? jwt.getExpiresAt() : Instant.now();
            authService.revokeToken(jwtId, expiration);
        }

        clearAuthCookie(response);

        Map<String, String> logoutResponse = new HashMap<>();
        logoutResponse.put("message", "Logout successful");
        return ResponseEntity.ok(logoutResponse);
    }

    @GetMapping("/csrf")
    public ResponseEntity<Map<String, String>> csrf() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "CSRF token initialized");
        return ResponseEntity.ok(response);
    }

    private void setAuthCookie(HttpServletResponse response, String email) {
        User user = userStore.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtService.generateToken(user);

        // Cookie lifetime matches the JWT expiration so the browser and the
        // token expire together.
        ResponseCookie cookie = ResponseCookie.from(AUTH_COOKIE_NAME, token)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite(cookieSameSite)
                .path("/")
                .maxAge(Duration.ofMillis(jwtExpirationMs))
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private void clearAuthCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(AUTH_COOKIE_NAME, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite(cookieSameSite)
                .path("/")
                .maxAge(Duration.ZERO)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
