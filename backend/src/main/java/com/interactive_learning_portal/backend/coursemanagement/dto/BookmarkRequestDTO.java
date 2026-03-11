package com.interactive_learning_portal.backend.coursemanagement.dto;

public class BookmarkRequestDTO {

    private Long userId;
    private Long videoId;

    public Long getUserId() {
        return userId;
    }

    public Long getVideoId() {
        return videoId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setVideoId(Long videoId) {
        this.videoId = videoId;
    }
}