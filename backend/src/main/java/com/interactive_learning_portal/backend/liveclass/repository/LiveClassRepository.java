package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LiveClassRepository extends JpaRepository<LiveClass, Long> {

    List<LiveClass> findByStatus(LiveClassStatus status);

    Page<LiveClass> findByStatus(LiveClassStatus status, Pageable pageable);

    List<LiveClass> findByCourse_Id(Long courseId);

    Optional<LiveClass> findTopByCourse_IdAndStatusOrderByScheduledTimeDesc(Long courseId, LiveClassStatus status);
}
