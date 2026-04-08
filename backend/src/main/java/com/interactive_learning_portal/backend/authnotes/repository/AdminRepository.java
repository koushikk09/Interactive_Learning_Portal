package com.interactive_learning_portal.backend.authnotes.repository;

import com.interactive_learning_portal.backend.authnotes.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {

    /**
     * Find an Admin by the linked User's id.
     *
     * Required by FeedbackService.mapRoleIds() — the JWT token carries users.id (sub claim),
     * not the admin PK. Without this method the ADMIN role lookup was using findById(userId)
     * which incorrectly treated the users.id as the admin table PK, causing a wrong lookup.
     */
    @Query("""
           SELECT a
           FROM Admin a
           JOIN FETCH a.user
           WHERE a.user.id = :userId
           """)
    Optional<Admin> findByUserId(@Param("userId")Long userId);
}