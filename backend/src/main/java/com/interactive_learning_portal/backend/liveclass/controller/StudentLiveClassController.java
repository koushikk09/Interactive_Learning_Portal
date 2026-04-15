package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.AttendanceRequest;
import com.interactive_learning_portal.backend.liveclass.entity.Attendance;
import com.interactive_learning_portal.backend.liveclass.enums.AttendanceStatus;
import com.interactive_learning_portal.backend.liveclass.service.AttendanceService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/student/live-classes")
@CrossOrigin
public class StudentLiveClassController {

    private final AttendanceService attendanceService;

    public StudentLiveClassController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/{id}/join")
    public Attendance join(@PathVariable("id") Long id, @RequestBody AttendanceRequest request) {
        Long studentId = request.getStudentId();
        if (studentId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "studentId is required");
        }
        try {
            return attendanceService.markJoin(id, studentId, LocalDateTime.now());
        } catch (ResponseStatusException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND && "Student not found".equals(ex.getReason())) {
                // Allow live room to proceed even if student record is missing.
                Attendance fallback = new Attendance();
                fallback.setLiveClassId(id);
                fallback.setStudentId(studentId);
                fallback.setStatus(AttendanceStatus.PRESENT);
                return fallback;
            }
            throw ex;
        }
    }

    @PostMapping("/{id}/leave")
    public Attendance leave(@PathVariable("id") Long id, @RequestBody AttendanceRequest request) {
        Long studentId = request.getStudentId();
        if (studentId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "studentId is required");
        }
        try {
            return attendanceService.markLeave(id, studentId, LocalDateTime.now());
        } catch (ResponseStatusException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND && "Student not found".equals(ex.getReason())) {
                Attendance fallback = new Attendance();
                fallback.setLiveClassId(id);
                fallback.setStudentId(studentId);
                fallback.setStatus(AttendanceStatus.LEFT);
                return fallback;
            }
            throw ex;
        }
    }
}

