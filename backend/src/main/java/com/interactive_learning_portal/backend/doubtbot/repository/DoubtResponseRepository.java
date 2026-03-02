package com.interactive_learning_portal.backend.doubtbot.repository;

import com.interactive_learning_portal.backend.doubtbot.entity.DoubtResponse;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoubtResponseRepository extends JpaRepository<DoubtResponse, Long> {

    // 🔹 Get all responses for a doubt
    List<DoubtResponse> findByDoubtIdOrderByCreatedAtAsc(Long doubtId);

    // 🔹 Get responses by teacher
    List<DoubtResponse> findByTeacherIdOrderByCreatedAtDesc(Long teacherId);

    // 🔹 Fetch responses with teacher & user details
    @Query("""
        SELECT dr FROM DoubtResponse dr
        LEFT JOIN FETCH dr.teacher t
        LEFT JOIN FETCH t.user
        WHERE dr.doubt.id = :doubtId
        ORDER BY dr.createdAt ASC
    """)
    List<DoubtResponse> findByDoubtIdWithTeacherDetails(@Param("doubtId") Long doubtId);

    // 🔹 Mark all responses as read for a doubt
    @Modifying
    @Query("""
        UPDATE DoubtResponse dr
        SET dr.isRead = true
        WHERE dr.doubt.id = :doubtId
    """)
    int markAllAsReadByDoubtId(@Param("doubtId") Long doubtId);

    // 🔹 Count unread responses for a doubt
    Long countByDoubtIdAndIsReadFalse(Long doubtId);

    // 🔹 Count unread responses for a student
    @Query("""
        SELECT COUNT(dr)
        FROM DoubtResponse dr
        WHERE dr.doubt.student.id = :studentId
        AND dr.isRead = false
    """)
    Long countUnreadByStudentId(@Param("studentId") Long studentId);
}