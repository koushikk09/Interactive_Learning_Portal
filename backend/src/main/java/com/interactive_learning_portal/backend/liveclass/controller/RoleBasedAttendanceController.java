package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.AttendanceRequest;
import com.interactive_learning_portal.backend.liveclass.entity.Attendance;
import com.interactive_learning_portal.backend.liveclass.enums.AttendanceStatus;
import com.interactive_learning_portal.backend.liveclass.service.AttendanceService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin
public class RoleBasedAttendanceController {

    private final AttendanceService attendanceService;

    public RoleBasedAttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/api/student/attendance/mark")
    public Attendance markAttendance(@RequestBody AttendanceRequest request) {
        return attendanceService.markAttendance(
                request.getLiveClassId(),
                request.getStudentId(),
                request.getStatus()
        );
    }

    @PutMapping("/api/student/attendance/update")
    public Attendance updateAttendance(
            @RequestParam Long liveClassId,
            @RequestParam Long studentId,
            @RequestParam AttendanceStatus status
    ) {
        return attendanceService.updateAttendance(liveClassId, studentId, status);
    }

    @GetMapping("/api/student/attendance/{liveClassId}")
    public Attendance getStudentAttendance(
            @PathVariable Long liveClassId,
            @RequestParam Long studentId
    ) {
        return attendanceService.getStudentAttendance(liveClassId, studentId);
    }

    @GetMapping("/api/teacher/attendance/live-class/{liveClassId}")
    public Map<String, Object> getAttendanceReport(@PathVariable Long liveClassId) {
        return attendanceService.getAttendanceReport(liveClassId);
    }
}
