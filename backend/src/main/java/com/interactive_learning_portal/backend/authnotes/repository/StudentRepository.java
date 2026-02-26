package com.interactive_learning_portal.backend.authnotes.repository;

import com.interactive_learning_portal.backend.authnotes.entity.Student;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    // existing
    Optional<Student> findByUser(User user);

    // fetch student + user together
    @Query("""
            SELECT s
            FROM Student s
            JOIN FETCH s.user
            WHERE s.id = :studentId
           """)
    Optional<Student> findByIdWithUser(@Param("studentId") Long studentId);

    // find student using user id
    @Query("""
            SELECT s
            FROM Student s
            WHERE s.user.id = :userId
           """)
    Optional<Student> findByUserId(@Param("userId") Long userId);
}