package com.interactive_learning_portal.backend.authnotes.repository;

import com.interactive_learning_portal.backend.authnotes.entity.Teacher;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import com.interactive_learning_portal.backend.authnotes.enums.VerificationStatus;

import java.util.Optional;

@Repository
public interface TeacherRepository
        extends JpaRepository<Teacher,Long> {
    Optional<Teacher> findByUser(User user);

    // Fetch Teacher with User (JOIN FETCH)
    @Query("""
           SELECT t
           FROM Teacher t
           JOIN FETCH t.user
           WHERE t.id = :id
           """)
    Optional<Teacher> findByIdWithUser(Long id);

    // Find Teacher using User ID
    @Query("""
           SELECT t
           FROM Teacher t
           JOIN FETCH t.user
           WHERE t.user.id = :userId
           """)
    Optional<Teacher> findByUserId(@Param("userId")Long userId);

    @Query("""
           SELECT DISTINCT t
           FROM Teacher t
           LEFT JOIN FETCH t.subjects
           JOIN FETCH t.user
           WHERE t.user.id = :userId
           """)
    Optional<Teacher> findByUserIdWithSubjects(@Param("userId") Long userId);

    // Find Teacher using User email
    @Query("""
           SELECT t
           FROM Teacher t
           JOIN FETCH t.user
           WHERE LOWER(t.user.email) = LOWER(:email)
           """)
    Optional<Teacher> findByUserEmail(String email);

    @Query("""
           SELECT t.user.id
           FROM Teacher t
           WHERE t.user.id = :userId
           """)
    Optional<Long> findUserIdByUserId(Long userId);

    @Query("""
           SELECT t.user.id
           FROM Teacher t
           WHERE LOWER(t.user.email) = LOWER(:email)
           """)
    Optional<Long> findUserIdByEmail(String email);
//    Optional<Teacher> findByUserId(Long userId);
    List<Teacher> findByVerificationStatus(VerificationStatus verificationStatus);
    @Query("""
       SELECT DISTINCT t
       FROM Teacher t
       JOIN FETCH t.user u
       JOIN t.subjects s
       WHERE s.id = :subjectId
       """)
    List<Teacher> findTeachersBySubjectId(@Param("subjectId") Long subjectId);
    @Query("""
       SELECT DISTINCT t
       FROM Teacher t
       JOIN FETCH t.user
       JOIN t.subjects s
       WHERE s.id = :subjectId
       AND t.verificationStatus = com.interactive_learning_portal.backend.authnotes.enums.VerificationStatus.APPROVED
       """)
    List<Teacher> findApprovedTeachersBySubjectId(@Param("subjectId") Long subjectId);

}
