package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.poll.PollCreateRequest;
import com.interactive_learning_portal.backend.liveclass.dto.poll.PollResponse;
import com.interactive_learning_portal.backend.liveclass.service.PollService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teacher/polls")
@CrossOrigin
public class TeacherPollController {

    private final PollService pollService;

    public TeacherPollController(PollService pollService) {
        this.pollService = pollService;
    }

    @PostMapping
    public PollResponse create(@RequestBody PollCreateRequest request) {
        return pollService.createPoll(request);
    }

    @PutMapping("/{pollId}/close")
    public PollResponse close(@PathVariable("pollId") Long pollId) {
        return pollService.closePoll(pollId);
    }
}

