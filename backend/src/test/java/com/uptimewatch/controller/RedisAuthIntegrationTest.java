package com.uptimewatch.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.uptimewatch.dto.LoginRequest;
import com.uptimewatch.dto.RegisterRequest;
import com.uptimewatch.session.JwtSession;
import com.uptimewatch.session.JwtSessionStore;
import com.uptimewatch.security.JwtService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class RedisAuthIntegrationTest {

    @Container
    private static final GenericContainer<?> redisContainer = new GenericContainer<>(
            DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void redisProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.redis.url", () ->
                "redis://" + redisContainer.getHost() + ":" + redisContainer.getMappedPort(6379));
        registry.add("jwt.secret", () -> Base64.getEncoder().encodeToString("test-secret-key-for-integration-tests".getBytes()));
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtSessionStore sessionStore;

    @Autowired
    private JwtService jwtService;

    @AfterEach
    void tearDown() {
    }

    @Test
    void testRegisterCreatesRedisSession() throws Exception {
        RegisterRequest request = new RegisterRequest("Test User", "test@example.com", "password123");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Account created successfully"))
                .andExpect(jsonPath("$.user.email").value("test@example.com"));

        String token = extractTokenFromResponse();
        assertNotNull(token);

        String jti = jwtService.extractJwtId(token);
        JwtSession session = sessionStore.getSessionByJti(jti);

        assertNotNull(session, "Redis session should be created after registration");
        assertEquals("test@example.com", session.getEmail());
        assertTrue(session.isActive());
    }

    @Test
    void testLoginCreatesRedisSession() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest("Test User", "login@example.com", "password123");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        LoginRequest loginRequest = new LoginRequest("login@example.com", "password123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Login successful"));

        String token = extractTokenFromResponse();
        assertNotNull(token);

        String jti = jwtService.extractJwtId(token);
        JwtSession session = sessionStore.getSessionByJti(jti);

        assertNotNull(session, "Redis session should be created after login");
        assertEquals("login@example.com", session.getEmail());
        assertTrue(session.isActive());
    }

    @Test
    void testEachLoginCreatesUniqueSession() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest("Test User", "multi@example.com", "password123");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        LoginRequest loginRequest = new LoginRequest("multi@example.com", "password123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk());

        String token1 = extractTokenFromResponse();
        String jti1 = jwtService.extractJwtId(token1);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk());

        String token2 = extractTokenFromResponse();
        String jti2 = jwtService.extractJwtId(token2);

        assertNotEquals(jti1, jti2, "Each login should create a unique session");
        assertTrue(sessionStore.isSessionActive(jti1));
        assertTrue(sessionStore.isSessionActive(jti2));
    }

    @Test
    void testLogoutDeletesRedisSession() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest("Test User", "logout@example.com", "password123");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        String token = extractTokenFromResponse();
        String jti = jwtService.extractJwtId(token);

        mockMvc.perform(post("/api/auth/logout")
                        .cookie(new org.springframework.mock.web.MockCookie("UPTIMEWATCH_ACCESS_TOKEN", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Logout successful"));

        JwtSession session = sessionStore.getSessionByJti(jti);
        assertNull(session, "Redis session should be deleted after logout");
    }

    @Test
    void testProtectedEndpointRequiresActiveRedisSession() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest("Test User", "protected@example.com", "password123");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        String token = extractTokenFromResponse();
        String jti = jwtService.extractJwtId(token);

        mockMvc.perform(get("/api/auth/me")
                        .cookie(new org.springframework.mock.web.MockCookie("UPTIMEWATCH_ACCESS_TOKEN", token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true));

        sessionStore.deleteSession(jti);

        mockMvc.perform(get("/api/auth/me")
                        .cookie(new org.springframework.mock.web.MockCookie("UPTIMEWATCH_ACCESS_TOKEN", token)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testInvalidTokenRejected() throws Exception {
        String invalidToken = "invalid.jwt.token";

        mockMvc.perform(get("/api/auth/me")
                        .cookie(new org.springframework.mock.web.MockCookie("UPTIMEWATCH_ACCESS_TOKEN", invalidToken)))
                .andExpect(status().isUnauthorized());
    }

    private String extractTokenFromResponse() throws Exception {
        org.springframework.mock.web.MockHttpServletResponse response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new LoginRequest("test@example.com", "password123"))))
                .andReturn()
                .getResponse();

        String setCookieHeader = response.getHeader("Set-Cookie");
        if (setCookieHeader != null && setCookieHeader.contains("UPTIMEWATCH_ACCESS_TOKEN=")) {
            int start = setCookieHeader.indexOf("UPTIMEWATCH_ACCESS_TOKEN=") + "UPTIMEWATCH_ACCESS_TOKEN=".length();
            int end = setCookieHeader.indexOf(";", start);
            return setCookieHeader.substring(start, end);
        }
        return null;
    }
}
