package com.uptimewatch.service;

import com.uptimewatch.dto.LoginRequest;
import com.uptimewatch.dto.RegisterRequest;
import com.uptimewatch.dto.UserResponse;
import com.uptimewatch.entity.User;
import com.uptimewatch.exception.DuplicateEmailException;
import com.uptimewatch.repository.UserStore;
import com.uptimewatch.security.JwtService;
import com.uptimewatch.session.JwtSessionStore;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    private final UserStore userStore;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final JwtSessionStore sessionStore;

    public AuthService(UserStore userStore, PasswordEncoder passwordEncoder, JwtService jwtService,
                      AuthenticationManager authenticationManager, JwtSessionStore sessionStore) {
        this.userStore = userStore;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.sessionStore = sessionStore;
    }

    public UserResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        if (userStore.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException("An account with this email already exists");
        }

        String passwordHash = passwordEncoder.encode(request.getPassword());
        User user = User.create(request.getFullName(), normalizedEmail, passwordHash);
        userStore.save(user);

        return toUserResponse(user);
    }

    public UserResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        User user = userStore.findByEmail(normalizedEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return toUserResponse(user);
    }

    public UserResponse getCurrentUser(String email) {
        User user = userStore.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return toUserResponse(user);
    }

    public void revokeToken(String jwtId) {
        sessionStore.deleteSession(jwtId);
    }

    private UserResponse toUserResponse(User user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail());
    }
}
