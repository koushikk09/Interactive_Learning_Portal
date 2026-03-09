package com.interactive_learning_portal.backend.payment.repository;

import com.interactive_learning_portal.backend.payment.entity.StudentPurchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentPurchaseRepository extends JpaRepository<StudentPurchase, Long> {

    /**
     * Returns all subject IDs the student can access right now.
     * A purchased course (JEE Full Course) gives access to all subjects under it.
     * Used by DoubtService to gate doubt creation.
     */
    @Query("""
        SELECT DISTINCT c.subject.id
        FROM StudentPurchase sp
        JOIN sp.plan pl
        JOIN pl.course c
        WHERE sp.student.id = :studentId
          AND sp.isActive = true
          AND (sp.expiryDate IS NULL OR sp.expiryDate > CURRENT_TIMESTAMP)
          AND c.subject IS NOT NULL
    """)
    List<Long> findAccessibleSubjectIdsByStudentId(@Param("studentId") Long studentId);

    /**
     * Single boolean check: does this student have active access to this subject?
     */
    @Query("""
        SELECT COUNT(sp) > 0
        FROM StudentPurchase sp
        JOIN sp.plan pl
        JOIN pl.course c
        WHERE sp.student.id = :studentId
          AND c.subject.id = :subjectId
          AND sp.isActive = true
          AND (sp.expiryDate IS NULL OR sp.expiryDate > CURRENT_TIMESTAMP)
    """)
    boolean hasActiveAccessToSubject(
            @Param("studentId") Long studentId,
            @Param("subjectId") Long subjectId);
}