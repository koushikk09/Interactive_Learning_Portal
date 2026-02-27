package com.example.coursemanagement.repository;

import com.example.coursemanagement.entity.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChapterRepository extends JpaRepository<Chapter, Long> {
}