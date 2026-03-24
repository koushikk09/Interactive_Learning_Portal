/*
 * Author: M. Chandrika Sruthi-Intern Batch 3
 * Description: Handles REST API endpoints for the test generation module.
 */

package com.interactive_learning_portal.backend.testgeneration.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.interactive_learning_portal.backend.testgeneration.service.CatalogService;

@RestController
@RequestMapping("/api/student")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/subjects")
    // Purpose: Handles the getSubjects operation for this feature.
    // Inputs: None
    // Output: ResponseEntity<List<SubjectSummary>>
    public ResponseEntity<List<SubjectSummary>> getSubjects() {
        List<SubjectSummary> response = catalogService.getAllSubjects().stream()
                .map(subject -> new SubjectSummary(subject.getId(), subject.getName()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/topics")
    // Purpose: Handles the getTopics operation for this feature.
    // Inputs: String subjectName
    // Output: ResponseEntity<List<TopicSummary>>
    public ResponseEntity<List<TopicSummary>> getTopics(@RequestParam String subjectName) {
        List<TopicSummary> response = catalogService.getTopicsBySubjectName(subjectName).stream()
                .map(topic -> new TopicSummary(topic.getId(), topic.getName()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/chapters")
    // Purpose: Handles the getChapters operation for this feature.
    // Inputs: String subjectName, String topicName
    // Output: ResponseEntity<List<ChapterSummary>>
    public ResponseEntity<List<ChapterSummary>> getChapters(
            @RequestParam String subjectName,
            @RequestParam String topicName) {
        List<ChapterSummary> response = catalogService.getChaptersBySubjectAndTopicName(subjectName, topicName).stream()
                .map(chapter -> new ChapterSummary(chapter.getId(), chapter.getName()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    public record SubjectSummary(Long id, String name) {}

    public record TopicSummary(Long id, String title) {}

    public record ChapterSummary(Long id, String title) {}
}
