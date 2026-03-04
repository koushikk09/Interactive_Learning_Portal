package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.interactive_learning_portal.backend.coursemanagement.dto.ChapterRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.ChapterResponseDTO;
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
    public ChapterResponseDTO createChapter(@RequestBody ChapterRequestDTO dto) {
        return service.saveChapter(dto);
    }

    @GetMapping
    public List<ChapterResponseDTO> getAllChapters() {
        return service.getAllChapters();
    }
}