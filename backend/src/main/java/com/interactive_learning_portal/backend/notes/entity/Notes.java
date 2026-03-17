package com.interactive_learning_portal.backend.notes.entity;

import com.interactive_learning_portal.backend.authnotes.entity.User;
import com.interactive_learning_portal.backend.notes.enums.NoteType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notes")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Notes {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id",nullable = false)
    private User user;

    private String title;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    private NoteType type;

    @Column(name = "is_favorite")
    private Boolean isFavorite = false;

    // OPTIONAL FIELDS (for video/live notes)
    private Long videoId;
    private Long topicId;
    private Integer videoTimestamp;
    private Long sessionId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // AUTO TIMESTAMP
    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isFavorite == null) isFavorite = false;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
