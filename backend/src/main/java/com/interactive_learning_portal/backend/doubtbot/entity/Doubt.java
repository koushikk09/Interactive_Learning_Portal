package com.interactive_learning_portal.backend.doubtbot.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "DOUBTS")
@Data
public class Doubt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ─── Foreign-key references (no JPA join – cross-module) ───────────────
    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "course_id")
    private Long courseId;

    @Column(name = "subject_id", nullable = false)
    private Long subjectId;

    @Column(name = "chapter_id")
    private Long chapterId;

    @Column(name = "topic_id")
    private Long topicId;

    // ─── Content ───────────────────────────────────────────────────────────
    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String questionText;

    // ─── Status ────────────────────────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DoubtStatus status = DoubtStatus.OPEN;

    @Column(nullable = false)
    private Boolean isActive = true;

    @Column(nullable = false)
    private Boolean resolved = false;

    private LocalDateTime resolvedAt;

    // ─── Timestamps ────────────────────────────────────────────────────────
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // ─── Relationships ─────────────────────────────────────────────────────
    @OneToMany(mappedBy = "doubt", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<DoubtAttachment> attachments = new ArrayList<>();

    @OneToMany(mappedBy = "doubt", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<DoubtResponse> responses = new ArrayList<>();

    // ─── Status enum ───────────────────────────────────────────────────────
    public enum DoubtStatus {
        OPEN, RESPONDED, RESOLVED
    }
}