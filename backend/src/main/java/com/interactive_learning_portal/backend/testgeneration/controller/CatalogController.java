package com.interactive_learning_portal.backend.testgeneration.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.interactive_learning_portal.backend.coursemanagement.entity.Chapter;
import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;
import com.interactive_learning_portal.backend.coursemanagement.entity.Topic;
import com.interactive_learning_portal.backend.testgeneration.service.CatalogService;

@RestController
@RequestMapping({ "/api/student", "/api" })
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/subjects")
    public ResponseEntity<List<Subject>> getSubjects() {
        return ResponseEntity.ok(catalogService.getAllSubjects());
    }

    @GetMapping("/topics")
    public ResponseEntity<List<Topic>> getTopics(@RequestParam Long subjectId) {
        return ResponseEntity.ok(catalogService.getTopicsBySubject(subjectId));
    }

    @GetMapping("/chapters")
    public ResponseEntity<List<Chapter>> getChapters(
            @RequestParam Long subjectId,
            @RequestParam Long topicId) {
        return ResponseEntity.ok(catalogService.getChaptersBySubjectAndTopic(subjectId, topicId));
    }
}
