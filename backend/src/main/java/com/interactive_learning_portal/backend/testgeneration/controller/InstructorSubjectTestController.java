package com.interactive_learning_portal.backend.testgeneration.controller;

import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.testgeneration.dto.InstructorSubjectQuestionView;
import com.interactive_learning_portal.backend.testgeneration.dto.InstructorSubjectTestCreateRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.InstructorSubjectTestView;
import com.interactive_learning_portal.backend.testgeneration.dto.LookupOption;
import com.interactive_learning_portal.backend.testgeneration.dto.SubjectTestAddQuestionsRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.SubjectTestRemoveQuestionsRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.SubjectTestScheduleRequest;
import com.interactive_learning_portal.backend.testgeneration.dto.SubjectTestUpdateRequest;
import com.interactive_learning_portal.backend.testgeneration.security.InstructorAuthGuard;
import com.interactive_learning_portal.backend.testgeneration.service.SubjectTestService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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

    @GetMapping("/catalog/exams")
    public List<LookupOption> listExams(HttpServletRequest request) {
        User instructor = auth.requireInstructor(request);
        return service.listAvailableExams(instructor.getId());
    }

    @GetMapping("/catalog/subjects")
    public List<LookupOption> listSubjects(HttpServletRequest request,
                                           @RequestParam Long examId) {
        User instructor = auth.requireInstructor(request);
        return service.listAvailableSubjects(instructor.getId(), examId);
    }

    @GetMapping("/catalog/topics")
    public List<LookupOption> listTopics(HttpServletRequest request,
                                         @RequestParam Long subjectId) {
        User instructor = auth.requireInstructor(request);
        return service.listAvailableTopics(instructor.getId(), subjectId);
    }

    @GetMapping("/catalog/chapters")
    public List<LookupOption> listChapters(HttpServletRequest request,
                                           @RequestParam Long subjectId,
                                           @RequestParam Long topicId) {
        User instructor = auth.requireInstructor(request);
        return service.listAvailableChapters(instructor.getId(), subjectId, topicId);
    }

    @GetMapping("/catalog/questions")
    public List<InstructorSubjectQuestionView> listQuestions(HttpServletRequest request,
                                                             @RequestParam Long examId,
                                                             @RequestParam Long subjectId,
                                                             @RequestParam(required = false) Long topicId,
                                                             @RequestParam(required = false) Long chapterId,
                                                             @RequestParam(required = false) String questionType,
                                                             @RequestParam(required = false) String search) {
        User instructor = auth.requireInstructor(request);
        return service.listAvailableQuestions(instructor.getId(), examId, subjectId, topicId, chapterId, questionType, search);
    }

    @PostMapping
    public InstructorSubjectTestView createTest(
            HttpServletRequest request,
            @Valid @RequestBody InstructorSubjectTestCreateRequest body) {

        User instructor = auth.requireInstructor(request);
        return service.createTest(body, instructor.getId());
    }

    @PostMapping("/{testId}/questions")
    public InstructorSubjectTestView addQuestions(
            HttpServletRequest request,
            @PathVariable Long testId,
            @Valid @RequestBody SubjectTestAddQuestionsRequest body) {

        User instructor = auth.requireInstructor(request);
        return service.addQuestions(testId, body, instructor.getId());
    }

    @DeleteMapping("/{testId}/questions")
    public InstructorSubjectTestView removeQuestions(
            HttpServletRequest request,
            @PathVariable Long testId,
            @Valid @RequestBody SubjectTestRemoveQuestionsRequest body) {

        User instructor = auth.requireInstructor(request);
        return service.removeQuestions(testId, body, instructor.getId());
    }

    @PutMapping("/{testId}/questions")
    public InstructorSubjectTestView replaceQuestions(
            HttpServletRequest request,
            @PathVariable Long testId,
            @Valid @RequestBody SubjectTestAddQuestionsRequest body) {

        User instructor = auth.requireInstructor(request);
        return service.replaceQuestions(testId, body, instructor.getId());
    }

    @GetMapping("/{testId}")
    public InstructorSubjectTestView getTest(
            HttpServletRequest request,
            @PathVariable Long testId) {

        User instructor = auth.requireInstructor(request);
        return service.getTest(testId, instructor.getId());
    }

    @GetMapping
    public List<InstructorSubjectTestView> listTests(
            HttpServletRequest request,
            @RequestParam(required = false) Long subjectId) {

        User instructor = auth.requireInstructor(request);
        return service.listTests(instructor.getId(), subjectId);
    }

    @PutMapping("/{testId}")
    public InstructorSubjectTestView updateTest(
            HttpServletRequest request,
            @PathVariable Long testId,
            @Valid @RequestBody SubjectTestUpdateRequest body) {

        User instructor = auth.requireInstructor(request);
        return service.updateTest(testId, body, instructor.getId());
    }

    @PostMapping("/{testId}/publish")
    public InstructorSubjectTestView publishTest(
            HttpServletRequest request,
            @PathVariable Long testId,
            @Valid @RequestBody SubjectTestScheduleRequest body) {

        User instructor = auth.requireInstructor(request);
        return service.publishTest(testId, body, instructor.getId());
    }

    @DeleteMapping("/{testId}")
    public void deleteTest(
            HttpServletRequest request,
            @PathVariable Long testId) {

        User instructor = auth.requireInstructor(request);
        service.deleteTest(testId, instructor.getId());
    }
}
