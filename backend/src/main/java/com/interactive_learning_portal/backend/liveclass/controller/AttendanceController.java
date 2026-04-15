package com.interactive_learning_portal.backend.liveclass.controller;
import com.interactive_learning_portal.backend.liveclass.dto.AttendanceRequest;
import com.interactive_learning_portal.backend.liveclass.dto.AttendanceReportResponse;
import com.interactive_learning_portal.backend.liveclass.entity.Attendance;
import com.interactive_learning_portal.backend.liveclass.enums.AttendanceStatus;
import com.interactive_learning_portal.backend.liveclass.service.AttendanceService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/attendance")
@CrossOrigin
public class AttendanceController {

    private final AttendanceService service;

    public AttendanceController(AttendanceService service) {
        this.service = service;
    }

    // Mark attendance
    @PostMapping("/mark")
    public Attendance markAttendance(@RequestBody AttendanceRequest request) {
        return service.markAttendance(
                request.getLiveClassId(),
                request.getStudentId(),
                request.getStatus()
        );
    }

    @PutMapping("/update")
    public Attendance updateAttendance(
            @RequestParam("liveClassId") Long liveClassId,
            @RequestParam("studentId") Long studentId,
            @RequestParam("status") AttendanceStatus status) {

        return service.updateAttendance(liveClassId, studentId, status);
    }

    // GET Student
    @GetMapping("/student")
    public Attendance getStudentAttendance(
            @RequestParam("liveClassId") Long liveClassId,
            @RequestParam("studentId") Long studentId) {

        return service.getStudentAttendance(liveClassId, studentId);
    }

    // REPORT
    @GetMapping("/report/{liveClassId}")
    public Map<String, Object> getAttendanceReport(
            @PathVariable("liveClassId") Long liveClassId) {

        return service.getAttendanceReport(liveClassId);
    }

    @PostMapping("/finalize/{liveClassId}")
    public AttendanceReportResponse finalizeAttendance(@PathVariable("liveClassId") Long liveClassId) {
        return service.finalizeAttendanceForClass(liveClassId);
    }
}

