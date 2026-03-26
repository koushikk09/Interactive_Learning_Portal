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

    // CREATE
    @PostMapping
    public TopicResponseDTO createTopic(@RequestBody TopicRequestDTO dto) {
        return topicService.createTopic(dto);
    }

    // GET BY SUBJECT
    @GetMapping("/subject/{subjectId}")
    public List<TopicResponseDTO> getTopics(@PathVariable Long subjectId) {
        return topicService.getTopicsBySubject(subjectId);
    }

    // UPDATE
    @PutMapping("/{id}")
    public TopicResponseDTO updateTopic(
            @PathVariable Long id,
            @RequestBody TopicRequestDTO dto) {

        return topicService.updateTopic(id, dto);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public void deleteTopic(@PathVariable Long id) {
        topicService.deleteTopic(id);
    }
}