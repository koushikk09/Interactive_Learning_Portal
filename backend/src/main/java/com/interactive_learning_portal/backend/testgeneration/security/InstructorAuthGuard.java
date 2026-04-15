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
public class InstructorAuthGuard {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    @Value("${sme.session.idle-minutes:1440}")
    private int idleMinutes;

    @Value("${sme.session.enforce-idle:false}")
    private boolean enforceIdle;

    @Value("${sme.session.enforce-session-id:false}")
    private boolean enforceSessionId;

    public InstructorAuthGuard(JwtUtil jwtUtil, UserRepository userRepository) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    // ✅ Require Teacher (Instructor) Access
    public User requireInstructor(HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");

        // ✅ Check header
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Bearer token required");
        }

        String token = authHeader.substring(7);

        // ✅ Validate token
        if (!jwtUtil.validateToken(token)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }

        Long userId = jwtUtil.extractUserId(token);
        String sessionId = jwtUtil.extractSessionId(token);

        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token");
        }

        // ✅ Fetch user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        // ✅ Session validation
        if (enforceSessionId) {
            if (user.getActiveSessionId() == null ||
                !user.getActiveSessionId().equals(sessionId)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session expired");
            }
        }

        // ✅ Idle timeout validation
        if (enforceIdle) {
            LocalDateTime lastActivity = user.getLastActivityTime();

            if (lastActivity != null &&
                lastActivity.isBefore(LocalDateTime.now().minusMinutes(idleMinutes))) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session expired");
            }
        }

        // ✅ ROLE CHECK (UPDATED → TEACHER)
        boolean isTeacher = user.getRoles().stream()
                .map(Role::getName)
                .anyMatch(role ->
                        "TEACHER".equalsIgnoreCase(role) ||
                        "ADMIN".equalsIgnoreCase(role)   // optional access
                );

        if (!isTeacher) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Teacher access required");
        }

        // ✅ Update last activity
        user.setLastActivityTime(LocalDateTime.now());
        userRepository.save(user);

        return user;
    }
}