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

    // CREATE
    @PostMapping
    public ChapterResponseDTO createChapter(@RequestBody ChapterRequestDTO dto) {
        return chapterService.createChapter(dto);
    }

    // GET BY TOPIC
    @GetMapping("/topic/{topicId}")
    public List<ChapterResponseDTO> getChapters(@PathVariable Long topicId) {
        return chapterService.getChaptersByTopic(topicId);
    }

    // UPDATE
    @PutMapping("/{id}")
    public ChapterResponseDTO updateChapter(
            @PathVariable Long id,
            @RequestBody ChapterRequestDTO dto) {

        return chapterService.updateChapter(id, dto);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public void deleteChapter(@PathVariable Long id) {
        chapterService.deleteChapter(id);
    }
}