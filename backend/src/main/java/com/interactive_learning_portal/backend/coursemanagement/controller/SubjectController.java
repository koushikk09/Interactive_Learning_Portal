package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.example.coursemanagement.entity.Subject;
import org.springframework.web.bind.annotation.*;
import com.example.coursemanagement.service.SubjectService;
import java.util.List;

@RestController
@RequestMapping("/api/subjects")
public class SubjectController {

    private final SubjectService service;

    public SubjectController(SubjectService service) {
        this.service = service;
    }

    @PostMapping
    public Subject createSubject(@RequestBody Subject subject) {
        return service.saveSubject(subject);
    }

    @GetMapping
    public List<Subject> getAllSubjects() {
        return service.getAllSubjects();
    }
}