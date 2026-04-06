package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LiveClassRepository extends JpaRepository<LiveClass, Long> {

    List<LiveClass> findByStatus(LiveClassStatus status);

    List<LiveClass> findByCourseId(Long courseId); // ADD THIS

    Optional<LiveClass> findTopByTeacherIdOrderByScheduledTimeDesc(Long teacherId);
}
