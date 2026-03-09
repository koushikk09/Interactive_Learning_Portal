package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.poll.PollCreateRequest;
import com.interactive_learning_portal.backend.liveclass.dto.poll.PollResponse;
import com.interactive_learning_portal.backend.liveclass.dto.poll.PollVoteRequest;
import com.interactive_learning_portal.backend.liveclass.service.PollService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/polls")
@CrossOrigin
public class PollController {

    private final PollService pollService;

    public PollController(PollService pollService) {
        this.pollService = pollService;
    }

    @PostMapping({"", "/teacher"})
    public PollResponse create(@RequestBody PollCreateRequest request) {
        return pollService.createPoll(request);
    }

    @PostMapping({"/{pollId}/vote", "/student/{pollId}/vote"})
    public PollResponse vote(@PathVariable Long pollId,
                             @RequestBody PollVoteRequest request) {
        return pollService.vote(pollId, request);
    }

    @PutMapping({"/{pollId}/close", "/teacher/{pollId}/close"})
    public PollResponse close(@PathVariable Long pollId) {
        return pollService.closePoll(pollId);
    }

    @GetMapping({"/{pollId}", "/teacher/{pollId}", "/student/{pollId}"})
    public PollResponse getById(@PathVariable Long pollId) {
        return pollService.getById(pollId);
    }

    @GetMapping({
            "/live-class/{liveClassId}",
            "/teacher/live-class/{liveClassId}",
            "/student/live-class/{liveClassId}"
    })
    public List<PollResponse> getByLiveClass(@PathVariable Long liveClassId) {
        return pollService.getByLiveClass(liveClassId);
    }
}

