/**
 * Author: B Tejaswini
 * Description: Contains business logic for liveclass features.
 */

package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.liveclass.dto.AttendanceSummaryResponse;
import com.interactive_learning_portal.backend.liveclass.entity.Attendance;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.entity.Quiz;
import com.interactive_learning_portal.backend.liveclass.enums.AttendanceStatus;
import com.interactive_learning_portal.backend.liveclass.enums.LiveClassStatus;
import com.interactive_learning_portal.backend.liveclass.repository.AttendanceRepository;
import com.interactive_learning_portal.backend.liveclass.repository.LiveClassRepository;
import com.interactive_learning_portal.backend.liveclass.repository.QuizAttemptRepository;
import com.interactive_learning_portal.backend.liveclass.repository.QuizRepository;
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
    private final QuizRepository quizRepository;
    private final QuizAttemptRepository quizAttemptRepository;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: AttendanceRepository attendanceRepo, LiveClassRepository liveClassRepo, AttendanceRuntimeTracker runtimeTracker, QuizRepository quizRepository, QuizAttemptRepository quizAttemptRepository
 * Output: Instance of class
 */
    public AttendanceService(AttendanceRepository attendanceRepo,
                             LiveClassRepository liveClassRepo,
                             AttendanceRuntimeTracker runtimeTracker,
                             QuizRepository quizRepository,
                             QuizAttemptRepository quizAttemptRepository) {
        this.attendanceRepo = attendanceRepo;
        this.liveClassRepo = liveClassRepo;
        this.runtimeTracker = runtimeTracker;
        this.quizRepository = quizRepository;
        this.quizAttemptRepository = quizAttemptRepository;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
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
        runtimeTracker.join(liveClassId, studentId, LocalDateTime.now());
        attendance.setStatus(AttendanceStatus.PRESENT);
        return attendanceRepo.save(attendance);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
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
        runtimeTracker.leave(liveClassId, studentId, LocalDateTime.now());
        attendance.setStatus(AttendanceStatus.LEFT);
        return attendanceRepo.save(attendance);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long liveClassId, Long studentId
 * Output: Attendance
 */
    public Attendance getStudentAttendance(Long liveClassId,
                                           Long studentId) {

        Attendance attendance = attendanceRepo
                .findByLiveClass_IdAndStudent_Id(liveClassId, studentId)
                .orElseThrow(() -> new RuntimeException("Attendance not found"));
        attendance.setStatus(resolveStatus(attendance.getLiveClass(), studentId));
        return attendanceRepo.save(attendance);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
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
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long liveClassId
 * Output: List<Attendance>
 */
    public List<Attendance> refreshStatuses(Long liveClassId) {
        List<Attendance> list = attendanceRepo.findByLiveClass_Id(liveClassId);
        for (Attendance attendance : list) {
            attendance.setStatus(resolveStatus(attendance.getLiveClass(), attendance.getStudentId()));
        }
        return attendanceRepo.saveAll(list);
    }

/**
 * Purpose: Processes business logic for liveclass feature.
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
            if (attendedSeconds <= 0 && attendance.getStatus() == AttendanceStatus.PRESENT) {
                // Preserve present status if runtime data was lost (server restart) but student had joined.
                continue;
            }
            attendance.setStatus(resolveStatus(liveClass, attendance.getStudentId()));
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
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long liveClassId, Long studentId
 * Output: boolean
 */
    public boolean isEligibleForQuiz(Long liveClassId, Long studentId) {
        LiveClass liveClass = liveClassRepo.findById(liveClassId)
                .orElseThrow(() -> new RuntimeException("Live class not found"));

        Attendance attendance = attendanceRepo
                .findByLiveClass_IdAndStudent_Id(liveClassId, studentId)
                .orElse(null);

        if (attendance == null) {
            return false;
        }

        AttendanceStatus status = resolveStatus(liveClass, studentId);
        if (attendance.getStatus() != status) {
            attendance.setStatus(status);
            attendanceRepo.save(attendance);
        }
        return status == AttendanceStatus.PRESENT;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: LiveClass liveClass, Long studentId
 * Output: AttendanceStatus
 */
    private AttendanceStatus resolveStatus(LiveClass liveClass, Long studentId) {
        if (liveClass == null || studentId == null) {
            return AttendanceStatus.ABSENT;
        }
        long attendedSeconds = runtimeTracker.totalSeconds(liveClass.getId(), studentId, LocalDateTime.now());

        if (liveClass.getStatus() == LiveClassStatus.CANCELLED) {
            return AttendanceStatus.ABSENT;
        }

        if (liveClass.getStatus() != LiveClassStatus.COMPLETED) {
            return AttendanceStatus.PRESENT;
        }

        if (attendedSeconds <= 0) {
            return hasQuizAttempt(liveClass.getId(), studentId)
                    ? AttendanceStatus.PRESENT
                    : AttendanceStatus.ABSENT;
        }
        int durationMinutes = liveClass.getDurationMinutes() == null ? 0 : liveClass.getDurationMinutes();
        long halfDurationSeconds = (durationMinutes * 60L) / 2L;
        return attendedSeconds >= halfDurationSeconds ? AttendanceStatus.PRESENT : AttendanceStatus.ABSENT;
    }

/**
 * Purpose: Processes business logic for liveclass feature.
 * Inputs: Long liveClassId, Long studentId
 * Output: boolean
 */
    private boolean hasQuizAttempt(Long liveClassId, Long studentId) {
        if (liveClassId == null || studentId == null) {
            return false;
        }
        Quiz quiz = quizRepository.findTopByLiveClass_IdOrderByIdDesc(liveClassId)
                .orElseGet(() -> quizRepository.findTopByClassIdNative(liveClassId).orElse(null));
        if (quiz == null || quiz.getId() == null) {
            return false;
        }
        return quizAttemptRepository.existsByQuiz_IdAndStudent_Id(quiz.getId(), studentId);
    }
}

