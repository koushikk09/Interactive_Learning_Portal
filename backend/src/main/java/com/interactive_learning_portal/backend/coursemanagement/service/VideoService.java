package com.interactive_learning_portal.backend.coursemanagement.service;

import com.interactive_learning_portal.backend.coursemanagement.dto.VideoRequestDTO;
import com.interactive_learning_portal.backend.coursemanagement.dto.VideoResponseDTO;
import com.interactive_learning_portal.backend.coursemanagement.entity.Chapter;
import com.interactive_learning_portal.backend.coursemanagement.entity.Video;
import com.interactive_learning_portal.backend.coursemanagement.repository.ChapterRepository;
import com.interactive_learning_portal.backend.coursemanagement.repository.VideoRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VideoService {

    private final VideoRepository videoRepository;
    private final ChapterRepository chapterRepository;

    public VideoResponseDTO createVideo(VideoRequestDTO dto) {

        Chapter chapter = chapterRepository.findById(dto.getChapterId())
                .orElseThrow(() -> new RuntimeException("Chapter not found"));

        Video video = new Video();
        video.setTitle(dto.getTitle());
        video.setVideoUrl(dto.getVideoUrl());
        video.setDurationSeconds(dto.getDurationSeconds());
        video.setDisplayOrder(dto.getDisplayOrder());
        video.setStudyMaterialUrl(dto.getStudymaterialUrl());
        video.setChapter(chapter);

        Video saved = videoRepository.save(video);

        VideoResponseDTO response = new VideoResponseDTO();
        response.setId(saved.getId());
        response.setTitle(saved.getTitle());
        response.setVideoUrl(saved.getVideoUrl());
        response.setDurationSeconds(saved.getDurationSeconds());
        response.setDisplayOrder(saved.getDisplayOrder());
        response.setChapterId(chapter.getId());
        response.setStudymaterialUrl(saved.getStudyMaterialUrl());

        return response;
    }

    public List<Video> getVideosByChapter(Long chapterId) {
        return videoRepository.findByChapterId(chapterId);
    }
}