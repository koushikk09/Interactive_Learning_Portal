package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.service.SubjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// ✅ FIX 2: Removed @CrossOrigin("*") — conflicts with CorsConfig which sets
// allowCredentials=true. Wildcard + credentials = browser blocks request.
// Global CorsConfig already handles CORS correctly for all endpoints.
@RestController
@RequestMapping("/api/subjects")
@RequiredArgsConstructor
public class SubjectController {

    private final SubjectService service;

    @PostMapping
    public ResponseEntity<Subject> createSubject(@RequestBody Subject subject) {
        return ResponseEntity.ok(service.saveSubject(subject));
    }

    @GetMapping
    public ResponseEntity<List<Subject>> getAllSubjects() {
        return ResponseEntity.ok(service.getAllSubjects());
    }

    @GetMapping("/unique")
    public ResponseEntity<List<String>> getUniqueSubjects() {
        return ResponseEntity.ok(service.getUniqueSubjects());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Subject> getSubjectById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getSubjectById(id));
    }
}