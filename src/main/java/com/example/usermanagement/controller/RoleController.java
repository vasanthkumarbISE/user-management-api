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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/roles")
public class RoleController {
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;

    public RoleController(RoleRepository roleRepository, PermissionRepository permissionRepository,
                          UserRepository userRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Object>> listRoles() {
        var data = roleRepository.findAll().stream().map(this::roleData).toList();
        return ResponseEntity.ok(ApiResponse.ok("Roles fetched successfully", data));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Object>> createRole(
            @Valid @RequestBody RoleRequests.CreateRole request) {
        if (roleRepository.existsByNameIgnoreCase(request.name())) {
            throw new IllegalArgumentException("Role already exists");
        }
        Role role = new Role();
        role.setName(request.name().trim());
        role.setDescription(request.description());
        role.setPermissions(resolvePermissions(request.permissions()));
        Role saved = roleRepository.save(role);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Role created successfully", roleData(saved)));
    }

    @PutMapping("/{id}/permissions")
    public ResponseEntity<ApiResponse<Object>> updatePermissions(
            @PathVariable Long id,
            @Valid @RequestBody RoleRequests.UpdateRolePermissions request) {
        Role role = roleRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Role not found"));
        role.setPermissions(resolvePermissions(request.permissions()));
        return ResponseEntity.ok(ApiResponse.ok("Role permissions updated", roleData(roleRepository.save(role))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRole(@PathVariable Long id) {
        Role role = roleRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Role not found"));
        if (role.getName().equalsIgnoreCase("Admin") || role.getName().equalsIgnoreCase("User")) {
            throw new IllegalArgumentException("The Admin and User roles cannot be deleted");
        }
        roleRepository.delete(role);
        return ResponseEntity.ok(ApiResponse.ok("Role deleted successfully", null));
    }

    @PutMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<Object>> assignRole(
            @PathVariable Long userId,
            @Valid @RequestBody RoleRequests.AssignRole request) {
        User user = userRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Role role = roleRepository.findByNameIgnoreCase(request.roleName())
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));
        user.setRole(role.getName());
        userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.ok("Role assigned successfully", UserResponse.from(user)));
    }

    private Set<Permission> resolvePermissions(Set<String> names) {
        return names.stream().map(name -> permissionRepository.findByName(name)
                        .orElseThrow(() -> new IllegalArgumentException("Unknown permission: " + name)))
                .collect(Collectors.toSet());
    }

    private Map<String, Object> roleData(Role role) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", role.getId());
        data.put("name", role.getName());
        data.put("description", role.getDescription());
        data.put("permissions", role.getPermissions().stream()
                .map(Permission::getName).sorted().toList());
        data.put("createdAt", role.getCreatedAt());
        return data;
    }
}