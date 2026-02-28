package com.interactive_learning_portal.backend.coursemanagement.controller;

import com.example.coursemanagement.entity.Videos;
import com.example.coursemanagement.service.VideoService;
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
    public Videos createVideo(@RequestBody Videos video) {
        return service.saveVideo(video);
    }

    @GetMapping
    public List<Videos> getAllVideos() {
        return service.getAllVideos();
    }
}