package com.interactive_learning_portal.backend.doubtbot.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "doubt_responses")
@Data
public class DoubtResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doubt_id", nullable = false)
    private Doubt doubt;

    @Column(name = "responder_id", nullable = false)
    private Long responderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "responder_role", nullable = false)
    private ResponderRole responderRole;

    @Column(name = "related_video_id")
    private Long relatedVideoId;

    @Column(name = "related_topic_id")
    private Long relatedTopicId;

    @Column(name = "response_text", columnDefinition = "TEXT", nullable = false)
    private String responseText;

    @Column(name = "is_helpful")
    private Boolean isHelpful;

    /** true once student opens the doubt — only counts TEACHER responses */
    @Column(name = "is_read", nullable = false)
    private Boolean isRead = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "response", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<DoubtAttachment> attachments = new ArrayList<>();

    public enum ResponderRole {
        TEACHER, STUDENT
    }
}