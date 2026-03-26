package com.interactive_learning_portal.backend.authnotes.repository;

import com.interactive_learning_portal.backend.authnotes.entity.ParentStudentMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParentStudentMappingRepository
        extends JpaRepository<ParentStudentMapping, Long> {

    // ── EXISTING (unchanged — used by feedback module) ────────────────────

    List<ParentStudentMapping> findByParentId(Long parentId);

    boolean existsByParentIdAndStudentId(Long parentId, Long studentId);

    // ── ADDED for payment module ──────────────────────────────────────────

    /**
     * Returns all student IDs linked to a given parent ID.
     * Used by PaymentService.getChildPurchasesForParent()
     */
    @Query("SELECT psm.studentId FROM ParentStudentMapping psm WHERE psm.parentId = :parentId")
    List<Long> findStudentIdsByParentId(@Param("parentId") Long parentId);
}