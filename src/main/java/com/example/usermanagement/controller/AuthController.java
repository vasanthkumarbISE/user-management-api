package com.example.usermanagement.controller;
import com.example.usermanagement.dto.*;
import com.example.usermanagement.entity.*;
import com.example.usermanagement.service.*;
import com.example.usermanagement.repository.*;
import com.example.usermanagement.exception.*;
import com.example.usermanagement.config.*;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.time.Instant;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserService userService;
    private final RefreshTokenRepository refreshTokenRepository;

    public AuthController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider,
            UserService userService,
            RefreshTokenRepository refreshTokenRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userService = userService;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @PostMapping("/users/signup")
    public ResponseEntity<ApiResponse<UserResponse>> signup(
            @Valid @RequestBody UserCreateRequest request) {
        UserResponse created = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("User registered successfully", created));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<ApiResponse<JwtAuthResponse>> login(
            @Valid @RequestBody JwtLoginRequest request) {
        User user = userRepository
                .findByEmailIgnoreCaseAndDeletedFalse(request.email().trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String accessToken = jwtTokenProvider.generateToken(user.getEmail(), user.getRole());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getEmail(), user.getRole());
        RefreshToken saved = refreshTokenRepository.findByUser(user).orElse(new RefreshToken());
        saved.setUser(user);
        saved.setToken(refreshToken);
        saved.setExpiresAt(Instant.now().plusSeconds(7 * 24 * 60 * 60));
        refreshTokenRepository.save(saved);
        JwtAuthResponse response = new JwtAuthResponse(
                accessToken,
                refreshToken,
                user.getEmail(),
                user.getRole(),
                "Login successful");
        return ResponseEntity.ok(ApiResponse.ok("Login successful", response));
    }

    @PostMapping("/auth/refresh")
    public ResponseEntity<ApiResponse<Map<String, String>>> refresh(
            @RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        if (refreshToken == null || !jwtTokenProvider.validateRefreshToken(refreshToken)) {
            throw new UnauthorizedException("Refresh token is invalid or expired");
        }
        String email = jwtTokenProvider.getEmailFromRefreshToken(refreshToken);
        User user = userRepository.findByEmailIgnoreCaseAndDeletedFalse(email)
                .orElseThrow(() -> new UnauthorizedException("Refresh token is invalid"));
        RefreshToken saved = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new UnauthorizedException("Refresh token has been cancelled"));
        if (!saved.getUser().getId().equals(user.getId())
                || saved.getExpiresAt().isBefore(Instant.now())) {
            throw new UnauthorizedException("Refresh token is invalid or expired");
        }
        String accessToken = jwtTokenProvider.generateToken(user.getEmail(), user.getRole());
        return ResponseEntity.ok(ApiResponse.ok("Access token refreshed",
                Map.of("accessToken", accessToken)));
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestBody(required = false) Map<String, String> body,
            org.springframework.security.core.Authentication authentication) {
        if (body != null && body.get("refreshToken") != null) {
            refreshTokenRepository.findByToken(body.get("refreshToken"))
                    .ifPresent(refreshTokenRepository::delete);
        } else if (authentication != null) {
            userRepository.findByEmailIgnoreCaseAndDeletedFalse(authentication.getName())
                    .ifPresent(refreshTokenRepository::deleteByUser);
        }
        return ResponseEntity.ok(
                ApiResponse.ok("Logged out successfully", null));
    }
}