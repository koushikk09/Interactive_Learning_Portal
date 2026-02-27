package com.interactive_learning_portal.backend.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.interactive_learning_portal.backend.auth.entity.UserRole;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {
}