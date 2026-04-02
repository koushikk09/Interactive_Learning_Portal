package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.poll.PollCreateRequest;
import com.interactive_learning_portal.backend.liveclass.dto.poll.PollResponse;
import com.interactive_learning_portal.backend.liveclass.dto.poll.PollVoteRequest;
import com.interactive_learning_portal.backend.liveclass.security.StudentAuthGuard;
import com.interactive_learning_portal.backend.liveclass.security.TeacherAuthGuard;
import com.interactive_learning_portal.backend.liveclass.service.PollService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/polls")
@CrossOrigin
public class PollController {

    private final PollService pollService;
    private final TeacherAuthGuard teacherAuthGuard;
    private final StudentAuthGuard studentAuthGuard;

    public PollController(PollService pollService,
                          TeacherAuthGuard teacherAuthGuard,
                          StudentAuthGuard studentAuthGuard) {
        this.pollService = pollService;
        this.teacherAuthGuard = teacherAuthGuard;
        this.studentAuthGuard = studentAuthGuard;
    }

    @PostMapping("/teacher")
    public PollResponse create(@RequestBody PollCreateRequest request,
                               HttpServletRequest httpRequest) {
        teacherAuthGuard.requireTeacher(httpRequest);
        return pollService.createPoll(request);
    }

    @PostMapping("/student/{pollId}/vote")
    public PollResponse vote(@PathVariable("pollId") Long pollId,
                             @RequestBody PollVoteRequest request,
                             HttpServletRequest httpRequest) {
        studentAuthGuard.requireStudent(httpRequest);
        return pollService.vote(pollId, request);
    }

    @PutMapping("/teacher/{pollId}/close")
    public PollResponse close(@PathVariable("pollId") Long pollId,
                              HttpServletRequest httpRequest) {
        teacherAuthGuard.requireTeacher(httpRequest);
        return pollService.closePoll(pollId);
    }

    @GetMapping({"/teacher/live-class/{liveClassId}", "/student/live-class/{liveClassId}"})
    public List<PollResponse> getByLiveClass(@PathVariable("liveClassId") Long liveClassId,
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

