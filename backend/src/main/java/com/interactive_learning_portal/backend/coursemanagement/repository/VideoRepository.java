package com.interactive_learning_portal.backend.coursemanagement.repository;

import com.interactive_learning_portal.backend.coursemanagement.entity.Videos;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VideoRepository extends JpaRepository<Videos, Long> {
}