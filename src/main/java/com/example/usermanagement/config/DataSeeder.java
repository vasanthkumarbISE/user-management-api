package com.example.usermanagement.config;
import com.example.usermanagement.dto.*;
import com.example.usermanagement.entity.*;
import com.example.usermanagement.repository.*;
import com.example.usermanagement.service.*;
import com.example.usermanagement.exception.*;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Set;

@Component
public class DataSeeder implements ApplicationRunner {
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(RoleRepository roleRepository, PermissionRepository permissionRepository,
                      UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<String> permissionNames = List.of(
                "VIEW_OWN_PROFILE", "UPDATE_OWN_PROFILE",
                "VIEW_ALL_USERS", "CREATE_USER", "UPDATE_ANY_USER",
                "CHANGE_USER_STATUS", "DELETE_USER",
                "MANAGE_ROLES", "ASSIGN_ROLE");

        for (String name : permissionNames) {
            if (permissionRepository.findByName(name).isEmpty()) {
                Permission permission = new Permission();
                permission.setName(name);
                permission.setDescription(name.toLowerCase().replace('_', ' '));
                permissionRepository.save(permission);
            }
        }

        Role admin = roleRepository.findByNameIgnoreCase("Admin").orElseGet(() -> {
            Role role = new Role();
            role.setName("Admin");
            role.setDescription("Full administrator");
            return roleRepository.save(role);
        });
        Role user = roleRepository.findByNameIgnoreCase("User").orElseGet(() -> {
            Role role = new Role();
            role.setName("User");
            role.setDescription("Standard user");
            return roleRepository.save(role);
        });

        Set<Permission> all = Set.copyOf(permissionRepository.findAll());
        admin.setPermissions(all);
        user.setPermissions(Set.of(
                permissionRepository.findByName("VIEW_OWN_PROFILE").orElseThrow(),
                permissionRepository.findByName("UPDATE_OWN_PROFILE").orElseThrow()));
        roleRepository.save(admin);
        roleRepository.save(user);

        if (userRepository.findByEmailIgnoreCaseAndDeletedFalse("admin@example.com").isEmpty()) {
            User adminUser = new User();
            adminUser.setFirstName("System");
            adminUser.setLastName("Admin");
            adminUser.setEmail("admin@example.com");
            adminUser.setAge(30);
            adminUser.setPhoneNumber("0000000000");
            adminUser.setPassword(passwordEncoder.encode("Admin123"));
            adminUser.setRole("Admin");
            adminUser.setStatus(UserStatus.ACTIVE);
            userRepository.save(adminUser);
        }
    }
}