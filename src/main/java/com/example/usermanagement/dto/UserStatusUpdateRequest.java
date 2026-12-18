package com.example.usermanagement.dto;
import com.example.usermanagement.entity.*;

import jakarta.validation.constraints.NotNull;

public record UserStatusUpdateRequest(
        @NotNull(message = "Status is required (ACTIVE or INACTIVE)")
        UserStatus status
) {}