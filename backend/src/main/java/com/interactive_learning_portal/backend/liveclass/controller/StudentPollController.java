package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.poll.PollResponse;
import com.interactive_learning_portal.backend.liveclass.dto.poll.PollVoteRequest;
import com.interactive_learning_portal.backend.liveclass.service.PollService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student/polls")
@CrossOrigin
public class StudentPollController {

    private final PollService pollService;

    public StudentPollController(PollService pollService) {
        this.pollService = pollService;
    }

    @PostMapping("/{pollId}/vote")
    public PollResponse vote(@PathVariable("pollId") Long pollId,
                             @RequestBody PollVoteRequest request) {
        return pollService.vote(pollId, request);
    }
}

