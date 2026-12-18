package com.example.usermanagement.dto;
import com.example.usermanagement.entity.*;

public record JwtAuthResponse(
        String accessToken,
        String refreshToken,
        String email,
        String role,
        String message
) {}