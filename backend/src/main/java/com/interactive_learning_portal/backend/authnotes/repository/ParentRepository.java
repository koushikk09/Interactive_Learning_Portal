package com.interactive_learning_portal.backend.authnotes.repository;

import com.interactive_learning_portal.backend.authnotes.entity.Parent;
import com.interactive_learning_portal.backend.authnotes.entity.Student;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParentRepository extends JpaRepository<Parent, Long> {

    // Fetch parent with user (JOIN FETCH)
    @Query("""
           SELECT p
           FROM Parent p
           JOIN FETCH p.user
           WHERE p.id = :id
           """)
    Optional<Parent> findByIdWithUser(Long id);

    // Find parent using User ID
    @Query("""
           SELECT p
           FROM Parent p
           JOIN FETCH p.user
           WHERE p.user.id = :userId
           """)
    Optional<Parent> findByUserId(Long userId);

    /**
     * Fetch all Student rows linked to a parent.
     *
     * This assumes your Parent entity has a @OneToMany or @ManyToMany
     * relationship named "students" (or a join table parent_student_links).
     *
     * Adjust the field name "p.students" to match your actual entity mapping.
     * Common alternatives:
     *   - p.linkedStudents
     *   - p.children
     *   - via a join table: SELECT s FROM Student s WHERE s.parent.id = :parentId
     *
     * Used by FeedbackService to:
     *  1. Verify that the studentId in a PARENT feedback request is actually
     *     linked to this parent (prevents a parent submitting feedback
     *     for someone else's child).
     *  2. Auto-resolve studentId when the parent has only one linked student.
     */
    @Query("""
           SELECT s
           FROM Parent p
           JOIN p.students s
           WHERE p.id = :parentId
           """)
    List<Student> findLinkedStudentsByParentId(@Param("parentId") Long parentId);
}
