package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.VideoRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.VideoResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.Videos;
import com.interactive_learning_portal.backend.coursemanagement.entity.Topic;
import com.interactive_learning_portal.backend.coursemanagement.repository.VideoRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.TopicRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VideoService {

    private final VideoRepository repository;
    private final TopicRepository topicRepository;

    public VideoService(VideoRepository repository,
                        TopicRepository topicRepository) {
        this.repository = repository;
        this.topicRepository = topicRepository;
    }

    public VideoResponseDTO saveVideo(VideoRequestDTO dto) {

        Videos video = new Videos();

        video.setTitle(dto.getTitle());
        video.setDescription(dto.getDescription());
        video.setVideoUrl(dto.getVideoUrl());
        video.setThumbnailUrl(dto.getThumbnailUrl());
        video.setDurationSeconds(dto.getDurationSeconds());
        video.setDisplayOrder(dto.getDisplayOrder());
        video.setIsDemo(dto.getIsDemo());
        video.setIsActive(dto.getIsActive());
        video.setTeacherId(dto.getTeacherId());
        video.setCreatedAt(LocalDateTime.now());

        if (dto.getStatus() != null) {
            video.setStatus(Videos.Status.valueOf(dto.getStatus().toUpperCase()));
        }

        Topic topic = topicRepository.findById(dto.getTopicId())
                .orElseThrow(() -> new RuntimeException("Topic not found"));

        video.setTopic(topic);

        Videos saved = repository.save(video);

        return mapToDTO(saved);
    }

    public List<VideoResponseDTO> getAllVideos() {
        return repository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private VideoResponseDTO mapToDTO(Videos video) {

        VideoResponseDTO dto = new VideoResponseDTO();

        dto.setId(video.getId());
        dto.setTitle(video.getTitle());
        dto.setDescription(video.getDescription());
        dto.setVideoUrl(video.getVideoUrl());
        dto.setThumbnailUrl(video.getThumbnailUrl());
        dto.setDurationSeconds(video.getDurationSeconds());
        dto.setDisplayOrder(video.getDisplayOrder());
        dto.setIsDemo(video.getIsDemo());
        dto.setIsActive(video.getIsActive());
        dto.setTeacherId(video.getTeacherId());
        dto.setStatus(video.getStatus().name());
        dto.setCreatedAt(video.getCreatedAt());
        dto.setUpdatedAt(video.getUpdatedAt());
        dto.setPublishedAt(video.getPublishedAt());

        if (video.getTopic() != null) {
            dto.setTopicId(video.getTopic().getId());
        }

        return dto;
    }
}