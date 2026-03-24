/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Contains access checks for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.security;

import com.interactive_learning_portal.backend.authnotes.entity.Role;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.authnotes.repository.UserRepository;
import com.interactive_learning_portal.backend.config.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AdminAuthGuard {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    @Value("${sme.session.idle-minutes:1440}")
    private int idleMinutes;
    @Value("${sme.session.enforce-idle:false}")
    private boolean enforceIdle;
    @Value("${sme.session.enforce-session-id:false}")
    private boolean enforceSessionId;

    public AdminAuthGuard(JwtUtil jwtUtil, UserRepository userRepository) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    // Purpose: Handles the requireAdmin operation for this feature.
    // Inputs: HttpServletRequest request
    // Output: User
    public User requireAdmin(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Bearer token required");
        }

        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }

        Long userId = jwtUtil.extractUserId(token);
        String sessionId = jwtUtil.extractSessionId(token);
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        if (enforceSessionId) {
            if (user.getActiveSessionId() == null || !user.getActiveSessionId().equals(sessionId)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session expired");
            }
        }

        if (enforceIdle) {
            LocalDateTime lastActivity = user.getLastActivityTime();
            if (lastActivity != null && lastActivity.isBefore(LocalDateTime.now().minusMinutes(idleMinutes))) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session expired");
            }
        }

        boolean isAdmin = user.getRoles().stream()
                .map(Role::getName)
                .anyMatch(role -> "ADMIN".equalsIgnoreCase(role));
        if (!isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
        }

        user.setLastActivityTime(LocalDateTime.now());
        userRepository.save(user);
        return user;
    }
}
