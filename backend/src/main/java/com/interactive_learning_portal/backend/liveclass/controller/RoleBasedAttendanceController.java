/**
 * Author: B Tejaswini
 * Description: Handles attendance APIs for teachers and students.
 */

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
// Feature: Liveclass module component
public class RoleBasedAttendanceController {

// Section: Fields and dependencies

    private final AttendanceService attendanceService;
    private final TeacherAuthGuard teacherAuthGuard;
    private final StudentAuthGuard studentAuthGuard;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: AttendanceService attendanceService, TeacherAuthGuard teacherAuthGuard, StudentAuthGuard studentAuthGuard
 * Output: Instance of class
 */
    public RoleBasedAttendanceController(AttendanceService attendanceService,
                                         TeacherAuthGuard teacherAuthGuard,
                                         StudentAuthGuard studentAuthGuard) {
        this.attendanceService = attendanceService;
        this.teacherAuthGuard = teacherAuthGuard;
        this.studentAuthGuard = studentAuthGuard;
    }

/**
 * Purpose: Handles API endpoint for liveclass feature.
 * Inputs: Long liveClassId, Long studentId, HttpServletRequest httpRequest
 * Output: Attendance
 */
    @GetMapping("/api/student/attendance/{liveClassId}")
    public Attendance getStudentAttendance(
            @PathVariable Long liveClassId,
            @RequestParam Long studentId,
            HttpServletRequest httpRequest
    ) {
        studentAuthGuard.requireStudent(httpRequest);
        return attendanceService.getStudentAttendance(liveClassId, studentId);
    }

/**
 * Purpose: Handles API endpoint for liveclass feature.
 * Inputs: Long liveClassId, HttpServletRequest request
 * Output: Map<String, Object>
 */
    @GetMapping("/api/teacher/attendance/live-class/{liveClassId}")
    public Map<String, Object> getAttendanceReport(@PathVariable Long liveClassId,
                                                   HttpServletRequest request) {
        teacherAuthGuard.requireTeacher(request);
        return attendanceService.getAttendanceReport(liveClassId);
    }

/**
 * Purpose: Handles API endpoint for liveclass feature.
 * Inputs: Long studentId, HttpServletRequest request
 * Output: AttendanceSummaryResponse
 */
    @GetMapping("/api/student/attendance/completed/summary")
    public AttendanceSummaryResponse getCompletedAttendanceSummary(@RequestParam Long studentId,
                                                                   HttpServletRequest request) {
        studentAuthGuard.requireStudent(request);
        return attendanceService.getCompletedAttendanceSummary(studentId);
    }
}
