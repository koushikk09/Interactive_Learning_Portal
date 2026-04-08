package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.liveclass.entity.Attendance;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.enums.AttendanceStatus;
import com.interactive_learning_portal.backend.liveclass.dto.AttendanceReportResponse;
import com.interactive_learning_portal.backend.liveclass.repository.AttendanceRepository;
import com.interactive_learning_portal.backend.liveclass.repository.LiveClassRepository;
import com.interactive_learning_portal.backend.authnotes.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepo;
    private final LiveClassRepository liveClassRepo;
    private final StudentRepository studentRepository;

    public AttendanceService(AttendanceRepository attendanceRepo,
                             LiveClassRepository liveClassRepo,
                             StudentRepository studentRepository) {
        this.attendanceRepo = attendanceRepo;
        this.liveClassRepo = liveClassRepo;
        this.studentRepository = studentRepository;
    }

    public Attendance markAttendance(Long liveClassId,
                                     Long studentId,
                                     AttendanceStatus status) {
        if (studentId == null || studentId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student ID is required");
        }
        if (!studentRepository.existsById(studentId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found");
        }
        LiveClass liveClass = getLiveClass(liveClassId);
        Attendance attendance = attendanceRepo
                .findByLiveClass_IdAndStudent_Id(liveClassId, studentId)
                .orElse(new Attendance());
        attendance.setLiveClass(liveClass);
        attendance.setStudentId(studentId);
        attendance.setStatus(status);
        return attendanceRepo.save(attendance);
    }

    public Attendance updateAttendance(Long liveClassId,
                                       Long studentId,
                                       AttendanceStatus status) {
        return markAttendance(liveClassId, studentId, status);
    }

    public Attendance markJoin(Long liveClassId, Long studentId, LocalDateTime joinedAt) {
        return markAttendance(liveClassId, studentId, AttendanceStatus.PRESENT);
    }

    public Attendance markLeave(Long liveClassId, Long studentId, LocalDateTime leftAt) {
        return markAttendance(liveClassId, studentId, AttendanceStatus.LEFT);
    }

    public Attendance updateFinalStatus(Long liveClassId,
                                       Long studentId,
                                       AttendanceStatus status,
                                       LocalDateTime atTime) {
        return markAttendance(liveClassId, studentId, status);
    }

    public Attendance getStudentAttendance(Long liveClassId,
                                           Long studentId) {

        return attendanceRepo
                .findByLiveClass_IdAndStudent_Id(liveClassId, studentId)
                .orElseThrow(() -> new RuntimeException("Attendance not found"));
    }

    public Map<String, Object> getAttendanceReport(Long liveClassId) {
        AttendanceReportResponse response = buildAttendanceReport(liveClassId);
        Map<String, Object> report = new HashMap<>();
        report.put("liveClassId", response.getLiveClassId());
        report.put("totalStudents", response.getTotalStudents());
        report.put("present", response.getPresent());
        report.put("left", response.getLeft());
        report.put("absent", response.getAbsent());
        return report;
    }

    public AttendanceReportResponse buildAttendanceReport(Long liveClassId) {
        List<Attendance> list = attendanceRepo.findByLiveClass_Id(liveClassId);

        long present = 0L;
        long left = 0L;
        long absent = 0L;

        for (Attendance attendance : list) {
            if (attendance.getStatus() == AttendanceStatus.PRESENT) {
                present++;
            } else if (attendance.getStatus() == AttendanceStatus.LEFT) {
                left++;
            } else {
                absent++;
            }
        }

        return new AttendanceReportResponse(liveClassId, list.size(), present, left, absent);
    }

    public AttendanceReportResponse finalizeAttendanceForClass(Long liveClassId) {
        return finalizeAttendanceForClass(liveClassId, LocalDateTime.now());
    }

    public AttendanceReportResponse finalizeAttendanceForClass(Long liveClassId, LocalDateTime endTime) {
        return buildAttendanceReport(liveClassId);
    }

    public Attendance finalizeStudentAttendance(Long liveClassId, Long studentId) {
        LiveClass liveClass = getLiveClass(liveClassId);
        Attendance attendance = attendanceRepo.findByLiveClass_IdAndStudent_Id(liveClassId, studentId)
                .orElseGet(() -> new Attendance(liveClass, studentId, AttendanceStatus.ABSENT));
        if (attendance.getLiveClass() == null) {
            attendance.setLiveClass(liveClass);
        }
        if (attendance.getStatus() == null) {
            attendance.setStatus(AttendanceStatus.ABSENT);
        }
        return attendanceRepo.save(attendance);
    }

    private LiveClass getLiveClass(Long liveClassId) {
        return liveClassRepo.findById(liveClassId)
                .orElseThrow(() -> new RuntimeException("Live class not found"));
    }

}

