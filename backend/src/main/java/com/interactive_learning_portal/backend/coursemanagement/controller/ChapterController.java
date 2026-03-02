package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.interactive_learning_portal.backend.coursemanagement.entity.Chapter;
import com.interactive_learning_portal.backend.coursemanagement.service.ChapterService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chapters")
public class ChapterController {

    private final ChapterService service;

    public ChapterController(ChapterService service) {
        this.service = service;
    }

    @PostMapping
    public Chapter createChapter(@RequestBody Chapter chapter) {
        return service.saveChapter(chapter);
    }

    @GetMapping
    public List<Chapter> getAllChapters() {
        return service.getAllChapters();
    }
}