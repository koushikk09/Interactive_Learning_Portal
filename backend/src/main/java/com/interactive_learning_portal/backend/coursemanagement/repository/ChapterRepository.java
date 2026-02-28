package com.interactive_learning_portal.backend.coursemanagement.repository;

import com.interactive_learning_portal.backend.coursemanagement.entity.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChapterRepository extends JpaRepository<Chapter, Long> {
}