package com.interactive_learning_portal.backend.authnotes.repository;

import com.interactive_learning_portal.backend.authnotes.entity.ParentStudentMapping;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParentStudentMappingRepository extends JpaRepository<ParentStudentMapping, Long> {
}
