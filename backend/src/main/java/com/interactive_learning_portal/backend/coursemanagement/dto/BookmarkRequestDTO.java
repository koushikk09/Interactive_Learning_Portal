package com.interactive_learning_portal.backend.coursemanagement.dto;

public class BookmarkRequestDTO {

    private Long studentId;
    private Long videoId;

    public Long getStudentId() {
        return studentId;
    }

    public Long getVideoId() {
        return videoId;
    }

    public void setStudentId(Long userId) {
        this.studentId = studentId;
    }

    public void setVideoId(Long videoId) {
        this.videoId = videoId;
    }
}