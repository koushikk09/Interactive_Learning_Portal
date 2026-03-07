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
    public ResponseEntity<List<SubjectSummary>> getSubjects() {
        List<SubjectSummary> response = catalogService.getAllSubjects().stream()
                .map(subject -> new SubjectSummary(subject.getId(), subject.getName()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/topics")
    public ResponseEntity<List<TopicSummary>> getTopics(@RequestParam String subjectName) {
        List<TopicSummary> response = catalogService.getTopicsBySubjectName(subjectName).stream()
<<<<<<< HEAD
                .map(topic -> new TopicSummary(topic.getId(), topic.getTitle()))
=======
                .map(topic -> new TopicSummary(topic.getName()))
>>>>>>> 5269a6bd529cdbf8a3c8ab456e732eab783a4dfd
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/chapters")
    public ResponseEntity<List<ChapterSummary>> getChapters(
            @RequestParam String subjectName,
            @RequestParam String topicName) {
        List<ChapterSummary> response = catalogService.getChaptersBySubjectAndTopicName(subjectName, topicName).stream()
<<<<<<< HEAD
                .map(chapter -> new ChapterSummary(chapter.getId(), chapter.getTitle()))
=======
                .map(chapter -> new ChapterSummary(chapter.getName()))
>>>>>>> 5269a6bd529cdbf8a3c8ab456e732eab783a4dfd
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    public record SubjectSummary(Long id, String name) {}

    public record TopicSummary(Long id, String title) {}

    public record ChapterSummary(Long id, String title) {}
}
