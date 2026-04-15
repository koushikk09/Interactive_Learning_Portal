package com.interactive_learning_portal.backend.liveclass.controller;

import com.interactive_learning_portal.backend.liveclass.dto.poll.PollResponse;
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

    @GetMapping("/{pollId}")
    public PollResponse getById(@PathVariable("pollId") Long pollId) {
        return pollService.getById(pollId);
    }

    @GetMapping("/live-class/{liveClassId}")
    public List<PollResponse> getByLiveClass(@PathVariable("liveClassId") Long liveClassId) {
        return pollService.getByLiveClass(liveClassId);
    }
}

