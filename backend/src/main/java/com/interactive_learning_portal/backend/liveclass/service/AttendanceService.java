package com.interactive_learning_portal.backend.liveclass.service;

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
public class AttendanceService {

    private final AttendanceRepository attendanceRepo;
    private final LiveClassRepository liveClassRepo;
    private final AttendanceRuntimeTracker runtimeTracker;

    public AttendanceService(AttendanceRepository attendanceRepo,
                             LiveClassRepository liveClassRepo,
                             AttendanceRuntimeTracker runtimeTracker) {
        this.attendanceRepo = attendanceRepo;
        this.liveClassRepo = liveClassRepo;
        this.runtimeTracker = runtimeTracker;
    }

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

    public Attendance trackLeave(Long liveClassId, Long studentId) {
        LiveClass liveClass = liveClassRepo.findById(liveClassId)
                .orElseThrow(() -> new RuntimeException("Live class not found"));

        Attendance attendance = attendanceRepo
                .findByLiveClass_IdAndStudent_Id(liveClassId, studentId)
                .orElse(new Attendance());

        attendance.setLiveClass(liveClass);
        attendance.setStudentId(studentId);
        runtimeTracker.leave(liveClassId, studentId, LocalDateTime.now());
        attendance.setStatus(resolveStatus(liveClass, studentId));
        return attendanceRepo.save(attendance);
    }

    public Attendance getStudentAttendance(Long liveClassId,
                                           Long studentId) {

        Attendance attendance = attendanceRepo
                .findByLiveClass_IdAndStudent_Id(liveClassId, studentId)
                .orElseThrow(() -> new RuntimeException("Attendance not found"));
        attendance.setStatus(resolveStatus(attendance.getLiveClass(), studentId));
        return attendanceRepo.save(attendance);
    }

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

    public List<Attendance> refreshStatuses(Long liveClassId) {
        List<Attendance> list = attendanceRepo.findByLiveClass_Id(liveClassId);
        for (Attendance attendance : list) {
            attendance.setStatus(resolveStatus(attendance.getLiveClass(), attendance.getStudentId()));
        }
        return attendanceRepo.saveAll(list);
    }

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
            return AttendanceStatus.ABSENT;
        }
        int durationMinutes = liveClass.getDurationMinutes() == null ? 0 : liveClass.getDurationMinutes();
        long halfDurationSeconds = (durationMinutes * 60L) / 2L;
        return attendedSeconds >= halfDurationSeconds ? AttendanceStatus.PRESENT : AttendanceStatus.ABSENT;
    }
}

