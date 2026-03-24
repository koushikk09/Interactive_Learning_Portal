/**
 * Author: B Tejaswini
 * Description: Spring Data repository for liveclass persistence.
 */

package com.interactive_learning_portal.backend.liveclass.repository;

import com.interactive_learning_portal.backend.liveclass.entity.Attendance;
import com.interactive_learning_portal.backend.liveclass.enums.AttendanceStatus;
import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// Feature: Liveclass module component
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

// Section: Fields and dependencies

/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long liveClassId
 * Output: long
 */
    long countByLiveClass_Id(Long liveClassId);

/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long liveClassId, AttendanceStatus status
 * Output: long
 */
    long countByLiveClass_IdAndStatus(Long liveClassId, AttendanceStatus status);

/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long liveClassId, Long studentId
 * Output: Optional<Attendance>
 */
    Optional<Attendance> findByLiveClass_IdAndStudent_Id(Long liveClassId, Long studentId);

/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long liveClassId
 * Output: List<Attendance>
 */
    List<Attendance> findByLiveClass_Id(Long liveClassId);

/**
 * Purpose: Interacts with database for liveclass data.
 * Inputs: Long studentId, LiveClassStatus status
 * Output: List<Attendance>
 */
    List<Attendance> findByStudent_IdAndLiveClass_Status(Long studentId, LiveClassStatus status);
}
