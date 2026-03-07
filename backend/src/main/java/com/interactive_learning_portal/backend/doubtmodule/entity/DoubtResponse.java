package com.interactive_learning_portal.backend.doubtmodule.entity;

import jakarta.persistence.*;
import lombok.Data;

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

    /**
     * The DB id of whoever responded.
     * If responderRole=TEACHER → this is teachers.id
     * If responderRole=STUDENT → this is students.id
     */
    @Column(nullable = false)
    private Long responderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResponderRole responderRole;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String responseText;

    /** Optional: teacher can tag a related video from the course */
    private Long relatedVideoId;

    /** True = student marked this response as helpful */
    private Boolean isHelpful;

    /** False until student opens the doubt detail — clears the notification badge */
    private Boolean isRead = false;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    /** Files attached by the teacher to their response */
    @OneToMany(mappedBy = "response", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DoubtResponseAttachment> attachments = new ArrayList<>();

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}