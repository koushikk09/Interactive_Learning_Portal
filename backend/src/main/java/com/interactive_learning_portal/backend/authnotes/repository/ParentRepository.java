package com.interactive_learning_portal.backend.authnotes.repository;

import com.interactive_learning_portal.backend.authnotes.entity.Parent;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ParentRepository extends JpaRepository<Parent, Long> {

    Optional<Parent> findByUser(User user);

    @Query("""
            SELECT p
            FROM Parent p
            JOIN FETCH p.user
            WHERE p.id = :parentId
           """)
    Optional<Parent> findByIdWithUser(@Param("parentId") Long parentId);

    @Query("""
            SELECT p
            FROM Parent p
            WHERE p.user.id = :userId
           """)
    Optional<Parent> findByUserId(@Param("userId") Long userId);
}