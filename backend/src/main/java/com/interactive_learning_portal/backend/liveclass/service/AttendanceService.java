/**
 * Author: B Tejaswini
 * Description: Contains business logic for liveclass features.
 */

package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.liveclass.dto.AttendanceSummaryResponse;
import com.interactive_learning_portal.backend.liveclass.entity.Attendance;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.enums.AttendanceStatus;
import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import com.interactive_learning_portal.backend.liveclass.repository.AttendanceRepository;
import com.interactive_learning_portal.backend.liveclass.repository.LiveClassRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
// Feature: Liveclass module component
public class AttendanceService {

// Section: Fields and dependencies

    private final AttendanceRepository attendanceRepo;
    private final LiveClassRepository liveClassRepo;
    private final AttendanceRuntimeTracker runtimeTracker;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: AttendanceRepository attendanceRepo, LiveClassRepository liveClassRepo, AttendanceRuntimeTracker runtimeTracker, QuizRepository quizRepository, QuizAttemptRepository quizAttemptRepository
 * Output: Instance of class
 */
    public AttendanceService(AttendanceRepository attendanceRepo,
                             LiveClassRepository liveClassRepo,
                             AttendanceRuntimeTracker runtimeTracker) {
        this.attendanceRepo = attendanceRepo;
        this.liveClassRepo = liveClassRepo;
        this.runtimeTracker = runtimeTracker;
    }

/**
 * Purpose: Tracks join.
 * Inputs: Long liveClassId, Long studentId
 * Output: Attendance
 */
    public Attendance trackJoin(Long liveClassId, Long studentId) {
        LiveClass liveClass = liveClassRepo.findById(liveClassId)
                .orElseThrow(() -> new RuntimeException("Live class not found"));

        Attendance attendance = attendanceRepo
                .findByLiveClass_IdAndStudent_Id(liveClassId, studentId)
                .orElse(new Attendance());

        attendance.setLiveClass(liveClass);
        attendance.setStudentId(studentId);
        long persistedSeconds = attendance.getAttendedSeconds() == null ? 0L : attendance.getAttendedSeconds();
        runtimeTracker.joinWithAccumulated(liveClassId, studentId, LocalDateTime.now(), persistedSeconds);
        attendance.setStatus(AttendanceStatus.PRESENT);
        return attendanceRepo.save(attendance);
    }

/**
 * Purpose: Tracks leave.
 * Inputs: Long liveClassId, Long studentId
 * Output: Attendance
 */
    public Attendance trackLeave(Long liveClassId, Long studentId) {
        LiveClass liveClass = liveClassRepo.findById(liveClassId)
                .orElseThrow(() -> new RuntimeException("Live class not found"));

        Attendance attendance = attendanceRepo
                .findByLiveClass_IdAndStudent_Id(liveClassId, studentId)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.BAD_REQUEST,
                        "Student has not joined this class"));

        if (attendance.getStatus() == AttendanceStatus.LEFT) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Student already left the class");
        }

        if (!runtimeTracker.isActive(liveClassId, studentId) && attendance.getStatus() != AttendanceStatus.PRESENT) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Student is not present in the class");
        }

        attendance.setLiveClass(liveClass);
        attendance.setStudentId(studentId);
        LocalDateTime now = LocalDateTime.now();
        runtimeTracker.leave(liveClassId, studentId, now);
        long totalSeconds = runtimeTracker.totalSeconds(liveClassId, studentId, now);
        attendance.setAttendedSeconds(Math.max(attendance.getAttendedSeconds(), totalSeconds));
        attendance.setStatus(AttendanceStatus.LEFT);
        return attendanceRepo.save(attendance);
    }

/**
 * Purpose: Tracks leave safely (no error if already left).
 * Inputs: Long liveClassId, Long studentId
 * Output: void
 */
    public void trackLeaveIfActive(Long liveClassId, Long studentId) {
        if (liveClassId == null || studentId == null) {
            return;
        }

        Attendance attendance = attendanceRepo
                .findByLiveClass_IdAndStudent_Id(liveClassId, studentId)
                .orElse(null);
        if (attendance == null) {
            return;
        }

        if (runtimeTracker.isActive(liveClassId, studentId)) {
            LocalDateTime now = LocalDateTime.now();
            runtimeTracker.leave(liveClassId, studentId, now);
            long totalSeconds = runtimeTracker.totalSeconds(liveClassId, studentId, now);
            attendance.setAttendedSeconds(Math.max(attendance.getAttendedSeconds(), totalSeconds));
            attendanceRepo.save(attendance);
        }

        if (attendance.getStatus() != AttendanceStatus.LEFT) {
            attendance.setStatus(AttendanceStatus.LEFT);
            attendanceRepo.save(attendance);
        }
    }

/**
 * Purpose: Closes any open sessions when class ends.
 * Inputs: Long liveClassId, LocalDateTime now
 * Output: void
 */
    public void closeOpenSessionsForClass(Long liveClassId, LocalDateTime now) {
        if (liveClassId == null) {
            return;
        }
        List<Attendance> list = attendanceRepo.findByLiveClass_Id(liveClassId);
        boolean changed = false;
        for (Attendance attendance : list) {
            Long studentId = attendance.getStudentId();
            if (studentId == null) {
                continue;
            }
            if (runtimeTracker.isActive(liveClassId, studentId)) {
                runtimeTracker.leave(liveClassId, studentId, now);
                long totalSeconds = runtimeTracker.totalSeconds(liveClassId, studentId, now);
                attendance.setAttendedSeconds(Math.max(attendance.getAttendedSeconds(), totalSeconds));
                changed = true;
                if (attendance.getStatus() == AttendanceStatus.PRESENT) {
                    attendance.setStatus(AttendanceStatus.LEFT);
                }
            }
        }
        if (changed) {
            attendanceRepo.saveAll(list);
        }
    }

/**
 * Purpose: Gets student attendance.
 * Inputs: Long liveClassId, Long studentId
 * Output: Attendance
 */
    public Attendance getStudentAttendance(Long liveClassId,
                                           Long studentId) {

        Attendance attendance = attendanceRepo
                .findByLiveClass_IdAndStudent_Id(liveClassId, studentId)
                .orElseThrow(() -> new RuntimeException("Attendance not found"));
        attendance.setStatus(resolveStatus(attendance));
        return attendanceRepo.save(attendance);
    }

/**
 * Purpose: Gets attendance report.
 * Inputs: Long liveClassId
 * Output: Map<String, Object>
 */
    public Map<String, Object> getAttendanceReport(Long liveClassId) {

        List<Attendance> list = refreshStatuses(liveClassId);

        long present = list.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
                .count();

        long left = list.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.LEFT)
                .count();

        long absent = list.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.ABSENT)
                .count();

        Map<String, Object> report = new HashMap<>();
        report.put("liveClassId", liveClassId);
        report.put("totalStudents", list.size());
        report.put("present", present);
        report.put("left", left);
        report.put("absent", absent);

        return report;
    }

/**
 * Purpose: Handles statuses.
 * Inputs: Long liveClassId
 * Output: List<Attendance>
 */
    public List<Attendance> refreshStatuses(Long liveClassId) {
        List<Attendance> list = attendanceRepo.findByLiveClass_Id(liveClassId);
        for (Attendance attendance : list) {
            attendance.setStatus(resolveStatus(attendance));
        }
        return attendanceRepo.saveAll(list);
    }

/**
 * Purpose: Gets completed attendance summary.
 * Inputs: Long studentId
 * Output: AttendanceSummaryResponse
 */
    public AttendanceSummaryResponse getCompletedAttendanceSummary(Long studentId) {
        List<LiveClass> completedClasses = liveClassRepo.findByStatus(LiveClassStatus.COMPLETED);
        List<Attendance> list = attendanceRepo.findByStudent_IdAndLiveClass_Status(studentId, LiveClassStatus.COMPLETED);
        List<Long> completedIds = completedClasses.stream().map(LiveClass::getId).toList();
        list = list.stream()
                .filter(a -> a.getLiveClass() != null && completedIds.contains(a.getLiveClass().getId()))
                .toList();
        for (Attendance attendance : list) {
            LiveClass liveClass = attendance.getLiveClass();
            if (liveClass == null) {
                attendance.setStatus(AttendanceStatus.ABSENT);
                continue;
            }
            long attendedSeconds = runtimeTracker.totalSeconds(liveClass.getId(), attendance.getStudentId(), LocalDateTime.now());
            attendance.setStatus(resolveStatus(attendance));
        }
        attendanceRepo.saveAll(list);

        long present = list.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
                .count();
        long total = completedClasses.size();
        long absent = Math.max(0, total - present);
        double rate = total > 0 ? (present * 100.0) / total : 0.0;

        AttendanceSummaryResponse response = new AttendanceSummaryResponse();
        response.setStudentId(studentId);
        response.setPresentCount(present);
        response.setAbsentCount(absent);
        response.setTotalClasses(total);
        response.setAttendanceRate(rate);
        return response;
    }

/**
 * Purpose: Checks eligible for quiz.
 * Inputs: Long liveClassId, Long studentId
 * Output: boolean
 */
    public boolean isEligibleForQuiz(Long liveClassId, Long studentId) {
        LiveClass liveClass = liveClassRepo.findById(liveClassId)
                .orElseThrow(() -> new RuntimeException("Live class not found"));

        if (liveClass.getStatus() != LiveClassStatus.COMPLETED) {
            return false;
        }

        Attendance attendance = attendanceRepo
                .findByLiveClass_IdAndStudent_Id(liveClassId, studentId)
                .orElse(null);

        if (attendance == null) {
            return false;
        }

        AttendanceStatus status = resolveStatus(attendance);
        if (attendance.getStatus() != status) {
            attendance.setStatus(status);
            attendanceRepo.save(attendance);
        }
        return status == AttendanceStatus.PRESENT;
    }

/**
 * Purpose: Resolves status.
 * Inputs: Attendance attendance
 * Output: AttendanceStatus
 */
    private AttendanceStatus resolveStatus(Attendance attendance) {
        if (attendance == null) {
            return AttendanceStatus.ABSENT;
        }
        LiveClass liveClass = attendance.getLiveClass();
        Long studentId = attendance.getStudentId();
        AttendanceStatus storedStatus = attendance.getStatus();
        long persistedSeconds = attendance.getAttendedSeconds() == null ? 0L : attendance.getAttendedSeconds();
        if (liveClass == null || studentId == null) {
            return AttendanceStatus.ABSENT;
        }
        long runtimeSeconds = runtimeTracker.totalSeconds(liveClass.getId(), studentId, LocalDateTime.now());
        long attendedSeconds = Math.max(persistedSeconds, runtimeSeconds);
        boolean active = runtimeTracker.isActive(liveClass.getId(), studentId);

        if (liveClass.getStatus() == LiveClassStatus.CANCELLED) {
            return AttendanceStatus.ABSENT;
        }

        if (liveClass.getStatus() != LiveClassStatus.COMPLETED) {
            if (active) {
                return AttendanceStatus.PRESENT;
            }
            if (attendedSeconds > 0) {
                return AttendanceStatus.LEFT;
            }
            if (storedStatus == AttendanceStatus.LEFT) {
                return AttendanceStatus.LEFT;
            }
            if (storedStatus == AttendanceStatus.PRESENT) {
                return AttendanceStatus.PRESENT;
            }
            return AttendanceStatus.ABSENT;
        }

        if (attendedSeconds <= 0) {
            return AttendanceStatus.ABSENT;
        }
        int durationMinutes = liveClass.getDurationMinutes() == null ? 0 : liveClass.getDurationMinutes();
        long halfDurationSeconds = (durationMinutes * 60L) / 2L;
        return attendedSeconds >= halfDurationSeconds ? AttendanceStatus.PRESENT : AttendanceStatus.ABSENT;
    }

}
