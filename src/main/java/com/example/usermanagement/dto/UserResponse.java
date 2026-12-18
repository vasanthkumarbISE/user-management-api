package com.example.usermanagement.dto;
import com.example.usermanagement.entity.*;

import java.time.Instant;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        Integer age,
        String role,
        UserStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    // Password is NOT included here so it is never returned in any API response
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                
                user.getPhoneNumber(),
                user.getAge(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}