package com.interactive_learning_portal.backend.authnotes.repository;


import com.interactive_learning_portal.backend.authnotes.entity.Student;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentRepository
        extends JpaRepository<Student,Long> {

    // ==========================================
    // Fetch Student with User (JOIN FETCH)
    // ==========================================
    @Query("""
           SELECT s
           FROM Student s
           JOIN FETCH s.user
           WHERE s.id = :id
           """)
    Optional<Student> findByIdWithUser(Long id);


    // ==========================================
    // Find Student using User ID
    // ==========================================
    @Query("""
           SELECT s
           FROM Student s
           JOIN FETCH s.user
           WHERE s.user.id = :userId
           """)
    Optional<Student> findByUserId(Long userId);
}