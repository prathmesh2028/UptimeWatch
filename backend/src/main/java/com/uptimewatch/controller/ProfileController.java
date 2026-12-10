package com.uptimewatch.controller;

import com.uptimewatch.dto.ChangePasswordRequest;
import com.uptimewatch.dto.EmailChangeConfirmRequest;
import com.uptimewatch.dto.EmailChangeRequest;
import com.uptimewatch.dto.ProfileResponse;
import com.uptimewatch.dto.UpdateProfileRequest;
import com.uptimewatch.service.ProfileService;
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
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private static final String AUTH_COOKIE_NAME = "UPTIMEWATCH_ACCESS_TOKEN";

    private final ProfileService profileService;
    private final boolean cookieSecure;
    private final String cookieSameSite;

    public ProfileController(ProfileService profileService,
                            @Value("${app.auth.cookie.secure:false}") boolean cookieSecure,
                            @Value("${app.auth.cookie.same-site:Lax}") String cookieSameSite) {
        this.profileService = profileService;
        this.cookieSecure = cookieSecure;
        this.cookieSameSite = cookieSameSite;
    }

    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> getProfile(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getClaimAsString("userId"));
        ProfileResponse profile = profileService.getProfile(userId);
        return ResponseEntity.ok(profile);
    }

    @PatchMapping("/me")
    public ResponseEntity<ProfileResponse> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getClaimAsString("userId"));
        ProfileResponse profile = profileService.updateProfile(userId, request);
        return ResponseEntity.ok(profile);
    }

    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletResponse response) {
        UUID userId = UUID.fromString(jwt.getClaimAsString("userId"));
        profileService.changePassword(userId, request);

        clearAuthCookie(response);

        Map<String, String> responseBody = new HashMap<>();
        responseBody.put("message", "Password changed successfully. Please sign in again.");
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/email-change/request")
    public ResponseEntity<Map<String, String>> requestEmailChange(
            @Valid @RequestBody EmailChangeRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getClaimAsString("userId"));
        profileService.requestEmailChange(userId, request);

        Map<String, String> responseBody = new HashMap<>();
        responseBody.put("message", "Email change verification sent. Please check your new email address.");
        return ResponseEntity.ok(responseBody);
    }

    @PostMapping("/email-change/confirm")
    public ResponseEntity<Map<String, String>> confirmEmailChange(
            @Valid @RequestBody EmailChangeConfirmRequest request,
            @AuthenticationPrincipal Jwt jwt,
            HttpServletResponse response) {
        UUID userId = UUID.fromString(jwt.getClaimAsString("userId"));
        profileService.confirmEmailChange(userId, request);

        clearAuthCookie(response);

        Map<String, String> responseBody = new HashMap<>();
        responseBody.put("message", "Email changed successfully. Please sign in with your new email address.");
        return ResponseEntity.ok(responseBody);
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
