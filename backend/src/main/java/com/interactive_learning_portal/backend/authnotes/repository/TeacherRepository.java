package com.interactive_learning_portal.backend.authnotes.repository;

import com.interactive_learning_portal.backend.authnotes.entity.Teacher;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TeacherRepository
        extends JpaRepository<Teacher,Long> {
    Optional<Teacher> findByUser(User user);
    // fetch teacher + user in single query
    @Query("""
            SELECT t
            FROM Teacher t
            JOIN FETCH t.user
            WHERE t.id = :teacherId
           """)
    Optional<Teacher> findByIdWithUser(@Param("teacherId") Long teacherId);

    // find using user id
    @Query("""
            SELECT t
            FROM Teacher t
            WHERE t.user.id = :userId
           """)
    Optional<Teacher> findByUserId(@Param("userId") Long userId);

}