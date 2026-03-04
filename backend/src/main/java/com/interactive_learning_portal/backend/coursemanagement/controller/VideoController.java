package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.interactive_learning_portal.backend.coursemanagement.dto.VideoRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.VideoResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.service.VideoService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    private final VideoService service;

    public VideoController(VideoService service) {
        this.service = service;
    }

    @PostMapping
    public VideoResponseDTO createVideo(@RequestBody VideoRequestDTO dto) {
        return service.saveVideo(dto);
    }

    @GetMapping
    public List<VideoResponseDTO> getAllVideos() {
        return service.getAllVideos();
    }
}