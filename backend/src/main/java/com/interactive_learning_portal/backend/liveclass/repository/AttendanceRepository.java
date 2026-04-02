package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.Attendance;
import com.interactive_learning_portal.backend.liveclass.enums.AttendanceStatus;
import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    long countByLiveClass_Id(Long liveClassId);

    long countByLiveClass_IdAndStatus(Long liveClassId, AttendanceStatus status);

    Optional<Attendance> findByLiveClass_IdAndStudent_Id(Long liveClassId, Long studentId);

    List<Attendance> findByLiveClass_Id(Long liveClassId);

    List<Attendance> findByStudent_IdAndLiveClass_Status(Long studentId, LiveClassStatus status);
}
