package com.interactive_learning_portal.backend.doubtbot.repository;

import com.interactive_learning_portal.backend.doubtbot.entity.DoubtResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoubtResponseRepository extends JpaRepository<DoubtResponse, Long> {

    List<DoubtResponse> findByDoubtIdOrderByCreatedAtAsc(Long doubtId);

    List<DoubtResponse> findByTeacherIdOrderByCreatedAtDesc(Long teacherId);

    @Query("SELECT dr FROM DoubtResponse dr " +
            "WHERE dr.doubt.id = :doubtId " +
            "ORDER BY dr.createdAt ASC")
    List<DoubtResponse> findByDoubtIdWithTeacherDetails(@Param("doubtId") Long doubtId);

    @Modifying
    @Query("UPDATE DoubtResponse dr SET dr.isRead = true WHERE dr.doubt.id = :doubtId")
    int markAllAsReadByDoubtId(@Param("doubtId") Long doubtId);

    long countByDoubtIdAndIsReadFalse(Long doubtId);
}