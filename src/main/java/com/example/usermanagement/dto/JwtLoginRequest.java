package com.example.usermanagement.dto;
import com.example.usermanagement.entity.*;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record JwtLoginRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Password is required")
        String password
) {}