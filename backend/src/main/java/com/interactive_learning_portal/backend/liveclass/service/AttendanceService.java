package com.interactive_learning_portal.backend.liveclass.service;

import com.interactive_learning_portal.backend.liveclass.entity.Attendance;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.enums.AttendanceStatus;
import com.interactive_learning_portal.backend.liveclass.repository.AttendanceRepository;
import com.interactive_learning_portal.backend.liveclass.repository.LiveClassRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepo;
    private final LiveClassRepository liveClassRepo;

    public AttendanceService(AttendanceRepository attendanceRepo,
                             LiveClassRepository liveClassRepo) {
        this.attendanceRepo = attendanceRepo;
        this.liveClassRepo = liveClassRepo;
    }

    public Attendance markAttendance(Long liveClassId,
                                     Long studentId,
                                     AttendanceStatus status) {

        LiveClass liveClass = liveClassRepo.findById(liveClassId)
                .orElseThrow(() -> new RuntimeException("Live class not found"));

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

        Attendance attendance = attendanceRepo
                .findByLiveClass_IdAndStudent_Id(liveClassId, studentId)
                .orElseThrow(() -> new RuntimeException("Attendance not found"));

        attendance.setStatus(status);

        return attendanceRepo.save(attendance);
    }

    public Attendance getStudentAttendance(Long liveClassId,
                                           Long studentId) {

        return attendanceRepo
                .findByLiveClass_IdAndStudent_Id(liveClassId, studentId)
                .orElseThrow(() -> new RuntimeException("Attendance not found"));
    }

    public Map<String, Object> getAttendanceReport(Long liveClassId) {

        List<Attendance> list = attendanceRepo.findByLiveClass_Id(liveClassId);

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
}

