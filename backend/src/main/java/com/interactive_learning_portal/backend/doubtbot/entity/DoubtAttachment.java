package com.interactive_learning_portal.backend.doubtbot.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Attachment stored as MEDIUMBLOB in DB.
 * No local disk / no cloud storage needed.
 * Frontend receives Base64-encoded data URI:
 *   "data:image/png;base64,<imageData>"
 *
 * response_id IS NULL     → question attachment
 * response_id IS NOT NULL → response attachment
 */
@Entity
@Table(name = "doubt_attachments")
@Data
public class DoubtAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doubt_id", nullable = false)
    private Doubt doubt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "response_id", nullable = true)
    private DoubtResponse response;

    @Column(name = "file_name", length = 255)
    private String fileName;

    /** MIME type, e.g. "image/png", "application/pdf" */
    @Column(name = "mime_type", length = 100, nullable = false)
    private String mimeType;

    /** Actual file bytes stored in DB */
    @Lob
    @Column(name = "image_data", nullable = false)
    private byte[] imageData;

    @Column(name = "file_size_kb")
    private Long fileSizeKb;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Transient
    public boolean isQuestionAttachment() { return response == null; }

    @Transient
    public boolean isResponseAttachment() { return response != null; }
}