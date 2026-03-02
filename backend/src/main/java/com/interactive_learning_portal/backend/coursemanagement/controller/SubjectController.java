package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import org.springframework.web.bind.annotation.*;
import com.interactive_learning_portal.backend.coursemanagement.service.SubjectService;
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

    @GetMapping("/{id}")
    public Subject getSubjectById(@PathVariable Long id) {
        return service.getSubjectById(id);
    }

    @GetMapping("/unique")
    public List<String> getUniqueSubjects() {
        return service.getUniqueSubjects();
    }
}