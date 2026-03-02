package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.entity.Videos;
import com.interactive_learning_portal.backend.coursemanagement.repository.VideoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VideoService {

    private final VideoRepository repository;

    public VideoService(VideoRepository repository) {
        this.repository = repository;
    }

    public Videos saveVideo(Videos video) {
        return repository.save(video);
    }

    public List<Videos> getAllVideos() {
        return repository.findAll();
    }
}