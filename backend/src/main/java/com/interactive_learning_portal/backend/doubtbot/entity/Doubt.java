package com.interactive_learning_portal.backend.doubtbot.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Doubt entity — one doubt belongs to a specific course AND subject.
 * course_id added so teacher sees only doubts in their assigned courses,
 * and student dropdown flows Course → Subject → Doubts.
 */
@Entity
@Table(name = "doubts")
@Data
public class Doubt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    /** NEW: which enrolled course this doubt belongs to */
    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(name = "subject_id", nullable = false)
    private Long subjectId;

    @Column(name = "chapter_id")
    private Long chapterId;

    @Column(name = "topic_id")
    private Long topicId;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(name = "question_text", columnDefinition = "TEXT", nullable = false)
    private String questionText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DoubtStatus status = DoubtStatus.OPEN;

    @Column(nullable = false)
    private Boolean resolved = false;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "doubt", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<DoubtAttachment> attachments = new ArrayList<>();

    @OneToMany(mappedBy = "doubt", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<DoubtResponse> responses = new ArrayList<>();

    public enum DoubtStatus {
        OPEN, RESPONDED, RESOLVED
    }
}