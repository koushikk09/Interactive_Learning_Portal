/**
 * Author: B Tejaswini
 * Description: Authorization guard for liveclass access.
 */

package com.interactive_learning_portal.backend.liveclass.security;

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
// Feature: Liveclass module component
public class TeacherAuthGuard {

// Section: Fields and dependencies

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    @Value("${liveclass.session.idle-minutes:1440}")
    private int idleMinutes;
    @Value("${liveclass.session.enforce-idle:false}")
    private boolean enforceIdle;
    @Value("${liveclass.session.enforce-session-id:false}")
    private boolean enforceSessionId;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: JwtUtil jwtUtil, UserRepository userRepository
 * Output: Instance of class
 */
    public TeacherAuthGuard(JwtUtil jwtUtil, UserRepository userRepository) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

/**
 * Purpose: Validates authorization for liveclass access.
 * Inputs: HttpServletRequest request
 * Output: User
 */
    public User requireTeacher(HttpServletRequest request) {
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

        boolean isTeacher = user.getRoles().stream()
                .map(Role::getName)
                .anyMatch(role -> "TEACHER".equalsIgnoreCase(role));
        if (!isTeacher) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Teacher access required");
        }

        user.setLastActivityTime(LocalDateTime.now());
        userRepository.save(user);
        return user;
    }
}
