package com.interactive_learning_portal.backend.coursemanagement.repository;

import com.example.coursemanagement.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
}