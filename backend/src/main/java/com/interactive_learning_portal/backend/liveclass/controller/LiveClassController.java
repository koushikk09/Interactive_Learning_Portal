package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.AttendanceReportResponse;
import com.interactive_learning_portal.backend.liveclass.entity.LiveClass;
import com.interactive_learning_portal.backend.liveclass.service.LiveClassService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/live-classes")
@CrossOrigin
public class LiveClassController {

    private final LiveClassService service;

    public LiveClassController(LiveClassService service) {
        this.service = service;
    }

    @GetMapping
    public List<LiveClass> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public LiveClass getById(@PathVariable("id") Long id) {
        return service.getById(id);
    }

    @GetMapping("/upcoming")
    public List<LiveClass> getUpcoming() {
        return service.getUpcoming();
    }

    @GetMapping("/ongoing")
    public List<LiveClass> getOngoing() {
        return service.getOngoing();
    }

    @GetMapping("/completed")
    public List<LiveClass> getCompleted() {
        return service.getCompleted();
    }

    @GetMapping("/{id}/attendance-report")
    public AttendanceReportResponse getAttendanceReport(@PathVariable("id") Long id) {
        return service.getAttendanceReport(id);
    }

    @GetMapping("/course/{courseId}/attendance-report")
    public AttendanceReportResponse getCourseAttendanceReport(@PathVariable("courseId") Long courseId) {
        return service.getAttendanceReportByCourse(courseId);
    }
}

