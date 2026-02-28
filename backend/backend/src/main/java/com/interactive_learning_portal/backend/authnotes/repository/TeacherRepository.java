package com.interactive_learning_portal.backend.authnotes.repository;

import com.interactive_learning_portal.backend.authnotes.entity.Teacher;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TeacherRepository
        extends JpaRepository<Teacher,Long> {
    Optional<Teacher> findByUser(User user);
    // ==========================================
    // Fetch Teacher with User (JOIN FETCH)
    // ==========================================
    @Query("""
           SELECT t
           FROM Teacher t
           JOIN FETCH t.user
           WHERE t.id = :id
           """)
    Optional<Teacher> findByIdWithUser(Long id);


    // ==========================================
    // Find Teacher using User ID
    // ==========================================
    @Query("""
           SELECT t
           FROM Teacher t
           JOIN FETCH t.user
           WHERE t.user.id = :userId
           """)
    Optional<Teacher> findByUserId(Long userId);

}