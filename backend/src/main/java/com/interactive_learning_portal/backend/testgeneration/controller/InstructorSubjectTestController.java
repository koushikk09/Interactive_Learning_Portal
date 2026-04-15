package com.interactive_learning_portal.backend.testgeneration.controller;

import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.testgeneration.dto.*;
import com.interactive_learning_portal.backend.testgeneration.security.InstructorAuthGuard;
import com.interactive_learning_portal.backend.testgeneration.service.SubjectTestService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/instructor/subject-tests")
public class InstructorSubjectTestController {

    private final SubjectTestService service;
    private final InstructorAuthGuard auth;

    public InstructorSubjectTestController(SubjectTestService service,
                                           InstructorAuthGuard auth) {
        this.service = service;
        this.auth = auth;
    }

    // ✅ CREATE TEST (exam + subject + questions)
    @PostMapping
    public InstructorSubjectTestView createTest(
            HttpServletRequest request,@Valid
            @RequestBody InstructorSubjectTestCreateRequest body) {

        User instructor = auth.requireInstructor(request);
        return service.createTest(body, instructor.getId());
    }

    // ✅ ADD QUESTIONS (by questionIds)
    @PostMapping("/{testId}/questions")
    public InstructorSubjectTestView addQuestions(
            HttpServletRequest request,
            @PathVariable Long testId,@Valid
            @RequestBody SubjectTestAddQuestionsRequest body) {

        User instructor = auth.requireInstructor(request);
        return service.addQuestions(testId, body, instructor.getId());
    }

    // ✅ REMOVE QUESTIONS
    @DeleteMapping("/{testId}/questions")
    public InstructorSubjectTestView removeQuestions(
            HttpServletRequest request,
            @PathVariable Long testId,@Valid
            @RequestBody SubjectTestRemoveQuestionsRequest body) {

        User instructor = auth.requireInstructor(request);
        return service.removeQuestions(testId, body, instructor.getId());
    }

    // ✅ REPLACE QUESTIONS (reset & add new)
    @PutMapping("/{testId}/questions")
    public InstructorSubjectTestView replaceQuestions(
            HttpServletRequest request,
            @PathVariable Long testId,@Valid
            @RequestBody SubjectTestAddQuestionsRequest body) {

        User instructor = auth.requireInstructor(request);
        return service.replaceQuestions(testId, body, instructor.getId());
    }

    // ✅ GET SINGLE TEST
   @GetMapping("/{testId}")
public InstructorSubjectTestView getTest(
        HttpServletRequest request,
        @PathVariable Long testId) {

    User instructor = auth.requireInstructor(request);
    return service.getTest(testId, instructor.getId()); // ✅ FIX
}

    // ✅ GET ALL TESTS (FILTER BY SUBJECT)
    @GetMapping
    public List<InstructorSubjectTestView> listTests(
            HttpServletRequest request,
            @RequestParam(required = false) Long subjectId) {

        User instructor = auth.requireInstructor(request);
        return service.listTests(instructor.getId(), subjectId);
    }

    // ✅ UPDATE TEST (exam / subject)
    @PutMapping("/{testId}")
    public InstructorSubjectTestView updateTest(
            HttpServletRequest request,
            @PathVariable Long testId,@Valid
            @RequestBody SubjectTestUpdateRequest body) {

        User instructor = auth.requireInstructor(request);
        return service.updateTest(testId, body, instructor.getId());
    }

    // ✅ PUBLISH TEST (start + end time)
    @PostMapping("/{testId}/publish")
    public InstructorSubjectTestView publishTest(
            HttpServletRequest request,
            @PathVariable Long testId,@Valid
            @RequestBody SubjectTestScheduleRequest body) {

        User instructor = auth.requireInstructor(request);
        return service.publishTest(testId, body, instructor.getId());
    }

    // ✅ DELETE TEST (soft delete)
    @DeleteMapping("/{testId}")
    public void deleteTest(
            HttpServletRequest request,
            @PathVariable Long testId) {

        User instructor = auth.requireInstructor(request);
        service.deleteTest(testId, instructor.getId());
    }
}