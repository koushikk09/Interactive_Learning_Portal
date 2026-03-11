package com.interactive_learning_portal.backend.coursemanagement.dto;

public class BookmarkResponseDTO {

    private Long videoId;
    private String videoTitle;
    private String videoUrl;

    public BookmarkResponseDTO(Long videoId, String videoTitle, String videoUrl) {
        this.videoId = videoId;
        this.videoTitle = videoTitle;
        this.videoUrl = videoUrl;
    }

    public Long getVideoId() {
        return videoId;
    }

    public String getVideoTitle() {
        return videoTitle;
    }

    public String getVideoUrl() {
        return videoUrl;
    }
}