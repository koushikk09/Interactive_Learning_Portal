package com.interactive_learning_portal.backend.testgeneration.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.interactive_learning_portal.backend.testgeneration.entity.Test;

public interface TestRepository extends JpaRepository<Test, Long> {
}