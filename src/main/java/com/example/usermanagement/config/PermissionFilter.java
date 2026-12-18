package com.example.usermanagement.config;
import com.example.usermanagement.dto.*;
import com.example.usermanagement.entity.*;
import com.example.usermanagement.repository.*;
import com.example.usermanagement.service.*;
import com.example.usermanagement.exception.*;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class PermissionFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String permission = requiredPermission(request);
            if (permission != null) {
                boolean allowed = authentication.getAuthorities().stream()
                        .anyMatch(authority -> authority.getAuthority().equals("PERM_" + permission));
                if (!allowed) {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"success\":false,\"message\":\"Forbidden\",\"data\":null,\"errors\":\"Insufficient permission\"}");
                    return;
                }
            }
        }
        filterChain.doFilter(request, response);
    }

    private String requiredPermission(HttpServletRequest request) {
        String method = request.getMethod();
        String path = request.getRequestURI();

        if ("GET".equals(method) && path.equals("/api/users/profile")) return "VIEW_OWN_PROFILE";
        if ("PUT".equals(method) && path.equals("/api/users/profile")) return "UPDATE_OWN_PROFILE";
        if ("GET".equals(method) && path.matches("/api/users/[0-9]+")) return "VIEW_ALL_USERS";
        if ("PUT".equals(method) && path.startsWith("/api/users/") && path.matches("/api/users/[0-9]+")) return "UPDATE_ANY_USER";
        if ("GET".equals(method) && path.equals("/api/users")) return "VIEW_ALL_USERS";
        if ("POST".equals(method) && path.equals("/api/users")) return "CREATE_USER";
        if ("PATCH".equals(method) && path.matches("/api/users/[0-9]+/status")) return "CHANGE_USER_STATUS";
        if ("DELETE".equals(method) && path.matches("/api/users/[0-9]+")) return "DELETE_USER";
        if (path.startsWith("/api/roles")) {
            if (path.matches("/api/roles/users/[0-9]+")) return "ASSIGN_ROLE";
            return "MANAGE_ROLES";
        }
        return null;
    }
}