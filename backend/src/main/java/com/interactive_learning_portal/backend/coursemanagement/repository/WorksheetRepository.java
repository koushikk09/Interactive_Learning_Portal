package com.interactive_learning_portal.backend.coursemanagement.repository;

import com.interactive_learning_portal.backend.coursemanagement.entity.Worksheet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorksheetRepository extends JpaRepository<Worksheet, Long> {

    List<Worksheet> findByChapterId(Long chapterId);
}