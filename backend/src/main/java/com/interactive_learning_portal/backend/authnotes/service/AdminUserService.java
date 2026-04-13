package com.interactive_learning_portal.backend.authnotes.service;

import com.interactive_learning_portal.backend.authnotes.dto.AdminUsersResponseDTO;
import com.interactive_learning_portal.backend.authnotes.dto.UserResponseDTO;
import com.interactive_learning_portal.backend.authnotes.dto.UserSummaryDTO;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.authnotes.enums.UserStatus; // ✅ IMPORTANT
import com.interactive_learning_portal.backend.authnotes.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository userRepository;

    public AdminUsersResponseDTO getAllUsers() {

        List<User> users = userRepository.findAll();

        // 🔹 Summary
        long total = users.size();

        long active = users.stream()
                .filter(u -> u.getStatus() == UserStatus.ACTIVE) // ✅ FIXED
                .count();

        long pending = users.stream()
                .filter(u -> u.getStatus() == UserStatus.PENDING) // ✅ FIXED
                .count();

        UserSummaryDTO summary = new UserSummaryDTO(total, active, pending);

        // 🔹 Users List
        List<UserResponseDTO> userList = users.stream().map(user -> {

            String lastActive = user.getLastActivityTime() == null
                    ? "Never"
                    : getTimeAgo(user.getLastActivityTime());

            return new UserResponseDTO(
                    user.getId(),
                    user.getFullName(),
                    user.getEmail(),
                    mapRole(user),
                    user.getStatus().name(), // ✅ FIXED (Enum → String)
                    user.getCreatedAt(),     // ✅ make sure this field exists
                    0, // TODO: replace with actual course count
                    lastActive
            );
        }).toList();

        return new AdminUsersResponseDTO(summary, userList);
    }

    private String mapRole(User user) {
        if (user.getEmail() != null && user.getEmail().contains("student")) {
            return "Student";
        }
        return "Teacher";
    }

    private String getTimeAgo(LocalDateTime time) {
        Duration duration = Duration.between(time, LocalDateTime.now());

        if (duration.toMinutes() < 60)
            return duration.toMinutes() + "m ago";

        if (duration.toHours() < 24)
            return duration.toHours() + "h ago";

        return duration.toDays() + "d ago";
    }
}