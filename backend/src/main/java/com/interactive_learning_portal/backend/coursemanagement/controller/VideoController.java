package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.interactive_learning_portal.backend.coursemanagement.dto.VideoRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.VideoResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.Video;
import com.interactive_learning_portal.backend.coursemanagement.service.VideoService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class VideoController {

    private final VideoService videoService;

    @PostMapping
    public VideoResponseDTO createVideo(@RequestBody VideoRequestDTO dto) {
        return videoService.createVideo(dto);
    }

    @GetMapping("/chapter/{chapterId}")
    public List<Video> getVideos(@PathVariable Long chapterId) {
        return videoService.getVideosByChapter(chapterId);
    }
}