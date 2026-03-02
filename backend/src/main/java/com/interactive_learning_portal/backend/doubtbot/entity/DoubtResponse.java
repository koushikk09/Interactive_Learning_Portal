package com.interactive_learning_portal.backend.doubtbot.entity;

import com.interactive_learning_portal.backend.doubtbot.entity.Doubt;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "DOUBT_RESPONSES")
@Data
public class DoubtResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doubt_id", nullable = false)
    private Doubt doubt;

    // teacher_id references TEACHERS table in auth module – stored as FK value only
    @Column(name = "teacher_id", nullable = false)
    private Long teacherId;

    @Column(name = "related_video_id")
    private Long relatedVideoId;

    @Column(name = "related_topic_id")
    private Long relatedTopicId;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String responseText;

    private Boolean isHelpful;

    @Column(nullable = false)
    private Boolean isRead = false;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}