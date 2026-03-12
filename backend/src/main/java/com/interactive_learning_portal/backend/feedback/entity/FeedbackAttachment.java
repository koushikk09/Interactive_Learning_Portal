package com.interactive_learning_portal.backend.feedback.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Stores file attachments for PARENT and APPLICATION feedback.
 * Reuses the same FileStorageService used by the Doubt module.
 */
@Entity
@Table(name = "feedback_attachments")
@Data
public class FeedbackAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "feedback_id", nullable = false)
    private Feedback feedback;

    /** Original filename shown to users */
    @Column(name = "file_name", length = 255, nullable = false)
    private String fileName;

    /** UUID-based stored filename returned by FileStorageService.storeFile() */
    @Column(name = "file_url", length = 500, nullable = false)
    private String fileUrl;

    /** MIME type e.g. image/png */
    @Column(name = "file_type", length = 100)
    private String fileType;

    @Column(name = "file_size_kb")
    private Long fileSizeKb;

    @CreationTimestamp
    @Column(name = "uploaded_at", updatable = false)
    private LocalDateTime uploadedAt;
}