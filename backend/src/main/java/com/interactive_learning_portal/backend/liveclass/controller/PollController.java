/**
 * Author: B Tejaswini
 * Description: Handles poll APIs for live classes.
 */

package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.poll.PollCreateRequest;
import com.interactive_learning_portal.backend.liveclass.dto.poll.PollResponse;
import com.interactive_learning_portal.backend.liveclass.dto.poll.PollVoteRequest;
import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.authnotes.repository.StudentRepository;
import com.interactive_learning_portal.backend.liveclass.security.StudentAuthGuard;
import com.interactive_learning_portal.backend.liveclass.security.TeacherAuthGuard;
import com.interactive_learning_portal.backend.liveclass.service.PollService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/polls")
@CrossOrigin
// Feature: Liveclass module component
public class PollController {

// Section: Fields and dependencies

    private final PollService pollService;
    private final TeacherAuthGuard teacherAuthGuard;
    private final StudentAuthGuard studentAuthGuard;
    private final StudentRepository studentRepository;

/**
 * Purpose: Initializes the class with required dependencies.
 * Inputs: PollService pollService, TeacherAuthGuard teacherAuthGuard, StudentAuthGuard studentAuthGuard
 * Output: Instance of class
 */
    public PollController(PollService pollService,
                          TeacherAuthGuard teacherAuthGuard,
                          StudentAuthGuard studentAuthGuard,
                          StudentRepository studentRepository) {
        this.pollService = pollService;
        this.teacherAuthGuard = teacherAuthGuard;
        this.studentAuthGuard = studentAuthGuard;
        this.studentRepository = studentRepository;
    }

/**
 * Purpose: Creates item.
 * Inputs: PollCreateRequest request, HttpServletRequest httpRequest
 * Output: PollResponse
 */
    @PostMapping("/teacher")
    public PollResponse create(@RequestBody PollCreateRequest request,
                               HttpServletRequest httpRequest) {
        teacherAuthGuard.requireTeacher(httpRequest);
        return pollService.createPoll(request);
    }

/**
 * Purpose: Handles task.
 * Inputs: Long pollId, PollVoteRequest request, HttpServletRequest httpRequest
 * Output: PollResponse
 */
    @PostMapping("/student/{pollId}/vote")
    public PollResponse vote(@PathVariable Long pollId,
                             @RequestBody PollVoteRequest request,
                             HttpServletRequest httpRequest) {
        User user = studentAuthGuard.requireStudent(httpRequest);
        if (request.getStudentId() == null || request.getStudentId() <= 0) {
            Long resolvedId = studentRepository.findByUserId(user.getId())
                    .map(student -> student.getId())
                    .orElse(null);
            if (resolvedId == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Student profile not found. Pass studentId in the vote request.");
            }
            request.setStudentId(resolvedId);
        }
        return pollService.vote(pollId, request);
    }

/**
 * Purpose: Closes item.
 * Inputs: Long pollId, HttpServletRequest httpRequest
 * Output: PollResponse
 */
    @PutMapping("/teacher/{pollId}/close")
    public PollResponse close(@PathVariable Long pollId,
                              HttpServletRequest httpRequest) {
        teacherAuthGuard.requireTeacher(httpRequest);
        return pollService.closePoll(pollId);
    }

/**
 * Purpose: Gets by live class.
 * Inputs: Long liveClassId, HttpServletRequest httpRequest
 * Output: List<PollResponse>
 */
    @GetMapping({"/teacher/live-class/{liveClassId}", "/student/live-class/{liveClassId}"})
    public List<PollResponse> getByLiveClass(@PathVariable Long liveClassId,
                                             HttpServletRequest httpRequest) {
        String path = httpRequest.getServletPath();
        if (path.startsWith("/api/polls/teacher")) {
            teacherAuthGuard.requireTeacher(httpRequest);
        } else if (path.startsWith("/api/polls/student")) {
            studentAuthGuard.requireStudent(httpRequest);
        }
        return pollService.getByLiveClass(liveClassId);
    }
}

