package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.interactive_learning_portal.backend.coursemanagement.dto.TopicRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.TopicResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.service.TopicService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/topics")
public class TopicController {

    private final TopicService service;

    public TopicController(TopicService service) {
        this.service = service;
    }

    @PostMapping
    public TopicResponseDTO createTopic(@RequestBody TopicRequestDTO dto) {
        return service.saveTopic(dto);
    }

    @GetMapping
    public List<TopicResponseDTO> getAllTopics() {
        return service.getAllTopics();
    }
}