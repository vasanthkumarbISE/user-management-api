package com.example.usermanagement.dto;
import com.example.usermanagement.entity.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.Set;

public class RoleRequests {
    public record CreateRole(
            @NotBlank String name,
            String description,
            @NotEmpty Set<String> permissions) {}

    public record UpdateRolePermissions(
            @NotEmpty Set<String> permissions) {}

    public record AssignRole(
            @NotBlank String roleName) {}
}