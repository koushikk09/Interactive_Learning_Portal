package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.AttendanceSummaryResponse;
import com.interactive_learning_portal.backend.liveclass.entity.Attendance;
import com.interactive_learning_portal.backend.liveclass.security.StudentAuthGuard;
import com.interactive_learning_portal.backend.liveclass.security.TeacherAuthGuard;
import com.interactive_learning_portal.backend.liveclass.service.AttendanceService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin
public class RoleBasedAttendanceController {

    private final AttendanceService attendanceService;
    private final TeacherAuthGuard teacherAuthGuard;
    private final StudentAuthGuard studentAuthGuard;

    public RoleBasedAttendanceController(AttendanceService attendanceService,
                                         TeacherAuthGuard teacherAuthGuard,
                                         StudentAuthGuard studentAuthGuard) {
        this.attendanceService = attendanceService;
        this.teacherAuthGuard = teacherAuthGuard;
        this.studentAuthGuard = studentAuthGuard;
    }

    @GetMapping("/api/student/attendance/{liveClassId}")
    public Attendance getStudentAttendance(
            @PathVariable("liveClassId") Long liveClassId,
            @RequestParam("studentId") Long studentId,
            HttpServletRequest httpRequest
    ) {
        studentAuthGuard.requireStudent(httpRequest);
        return attendanceService.getStudentAttendance(liveClassId, studentId);
    }

    @GetMapping("/api/teacher/attendance/live-class/{liveClassId}")
    public Map<String, Object> getAttendanceReport(@PathVariable("liveClassId") Long liveClassId,
                                                   HttpServletRequest request) {
        teacherAuthGuard.requireTeacher(request);
        return attendanceService.getAttendanceReport(liveClassId);
    }

    @GetMapping("/api/student/attendance/completed/summary")
    public AttendanceSummaryResponse getCompletedAttendanceSummary(@RequestParam("studentId") Long studentId,
                                                                   HttpServletRequest request) {
        studentAuthGuard.requireStudent(request);
        return attendanceService.getCompletedAttendanceSummary(studentId);
    }
}
