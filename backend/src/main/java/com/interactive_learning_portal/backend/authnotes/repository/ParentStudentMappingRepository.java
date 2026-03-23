package com.interactive_learning_portal.backend.authnotes.repository;

import com.interactive_learning_portal.backend.authnotes.entity.ParentStudentMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParentStudentMappingRepository
        extends JpaRepository<ParentStudentMapping, Long> {

    // Get all mappings for a parent
    List<ParentStudentMapping> findByParentId(Long parentId);

    // Optional: check if specific mapping exists
    boolean existsByParentIdAndStudentId(Long parentId, Long studentId);
}
