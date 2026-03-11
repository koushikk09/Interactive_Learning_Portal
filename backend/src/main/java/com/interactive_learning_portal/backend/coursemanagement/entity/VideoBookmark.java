package com.interactive_learning_portal.backend.coursemanagement.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "video_bookmarks",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id","video_id"}))
public class VideoBookmark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "video_id", nullable = false)
    private Long videoId;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public VideoBookmark() {}

    public VideoBookmark(Long userId, Long videoId) {
        this.userId = userId;
        this.videoId = videoId;
    }

    public Long getId() { return id; }

    public Long getUserId() { return userId; }

    public Long getVideoId() { return videoId; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setUserId(Long userId) { this.userId = userId; }

    public void setVideoId(Long videoId) { this.videoId = videoId; }
}