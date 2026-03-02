package com.interactive_learning_portal.backend.authnotes.repository;

import com.interactive_learning_portal.backend.authnotes.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdminRepository
        extends JpaRepository<Admin,Long> {}