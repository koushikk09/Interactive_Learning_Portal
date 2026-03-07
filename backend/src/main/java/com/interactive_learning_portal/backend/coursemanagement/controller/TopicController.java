package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.interactive_learning_portal.backend.coursemanagement.dto.*;
import com.interactive_learning_portal.backend.coursemanagement.entity.Topic;
import com.interactive_learning_portal.backend.coursemanagement.service.TopicService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/topics")
@RequiredArgsConstructor
public class TopicController {

    private final TopicService topicService;

    @PostMapping
    public TopicResponseDTO createTopic(@RequestBody TopicRequestDTO dto) {
        return topicService.createTopic(dto);
    }

    @GetMapping("/subject/{subjectId}")
    public List<Topic> getTopics(@PathVariable Long subjectId) {
        return topicService.getTopicsBySubject(subjectId);
    }
}