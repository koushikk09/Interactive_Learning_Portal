package com.interactive_learning_portal.backend.authnotes.repository;

import com.interactive_learning_portal.backend.authnotes.entity.Parent;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ParentRepository
        extends JpaRepository<Parent,Long> {

    // ==========================================
    // Fetch parent with user (JOIN FETCH)
    // ==========================================
    @Query("""
           SELECT p
           FROM Parent p
           JOIN FETCH p.user
           WHERE p.id = :id
           """)
    Optional<Parent> findByIdWithUser(Long id);


    // ==========================================
    // Find parent using User ID
    // ==========================================
    @Query("""
           SELECT p
           FROM Parent p
           JOIN FETCH p.user
           WHERE p.user.id = :userId
           """)
    Optional<Parent> findByUserId(Long userId);
}