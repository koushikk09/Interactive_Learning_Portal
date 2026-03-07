package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.interactive_learning_portal.backend.coursemanagement.dto.ChapterRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.ChapterResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.Chapter;
import com.interactive_learning_portal.backend.coursemanagement.service.ChapterService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chapters")
@RequiredArgsConstructor
public class ChapterController {

    private final ChapterService chapterService;

    @PostMapping
    public ChapterResponseDTO createChapter(@RequestBody ChapterRequestDTO dto) {
        return chapterService.createChapter(dto);
    }

    @GetMapping("/topic/{topicId}")
    public List<Chapter> getChapters(@PathVariable Long topicId) {
        return chapterService.getChaptersByTopic(topicId);
    }
}