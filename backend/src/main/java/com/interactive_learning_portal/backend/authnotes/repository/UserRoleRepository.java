package com.interactive_learning_portal.backend.authnotes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.interactive_learning_portal.backend.authnotes.entity.UserRole;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {
}
