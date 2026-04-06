/**  Author name: Emireddy Roshini
 * Entity representing a single attachment for both doubt questions and doubt responses.
 */
package com.interactive_learning_portal.backend.doubtbot.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Single attachment table for BOTH doubt question attachments AND response attachments.
 *
 * response_id IS NULL     → attachment belongs to the doubt question (uploaded by student)
 * response_id IS NOT NULL → attachment belongs to a response (uploaded by teacher or student)
 */
@Entity
@Table(name = "doubt_attachments", indexes = {
        @Index(name = "idx_da_doubt_id",    columnList = "doubt_id"),
        @Index(name = "idx_da_response_id", columnList = "response_id")
})
@Data
public class DoubtAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doubt_id", nullable = false)
    private Doubt doubt;

    /**
     * NULL  = this file was attached to the question itself
     * NOT NULL = this file was attached to a specific response
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "response_id", nullable = true)
    private DoubtResponse response;

    @Column(name = "file_name", length = 255)
    private String fileName;

    @Column(name = "file_url", length = 500, nullable = false)
    private String fileUrl;

    @Column(name = "file_type", length = 100)
    private String fileType;

    @Column(name = "file_size_kb")
    private Long fileSizeKb;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // ── Convenience helpers ──────────────────────────────────────────────────

    /** True if this attachment belongs to the question, not a response */
    @Transient
    public boolean isQuestionAttachment() {
        return response == null;
    }

    /** True if this attachment belongs to a response */
    @Transient
    public boolean isResponseAttachment() {
        return response != null;
    }
}