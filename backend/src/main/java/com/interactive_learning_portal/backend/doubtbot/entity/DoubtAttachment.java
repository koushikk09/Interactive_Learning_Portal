/**
 * Entity representing a single attachment for both doubt questions and doubt responses.
 *
 * Table: "doubt_attachments"
 *
 * Key concepts:
 * - A single table is used for both question and response attachments.
 *   - `response` is NULL → attachment belongs to the doubt question (uploaded by student).
 *   - `response` is NOT NULL → attachment belongs to a specific doubt response (uploaded by teacher or student).
 *
 * Fields:
 * 1. `id`: primary key of the attachment.
 * 2. `doubt`: many-to-one relationship linking the attachment to its parent doubt.
 * 3. `response`: optional many-to-one relationship linking to a specific doubt response.
 * 4. `fileName`: original name of the uploaded file.
 * 5. `fileUrl`: URL/path where the file is stored (required).
 * 6. `fileType`: MIME type or file format (e.g., "image/png", "pdf").
 * 7. `fileSizeKb`: size of the file in kilobytes.
 * 8. `createdAt`: automatically generated timestamp when the attachment was created.
 *
 * Convenience helpers:
 * - `isQuestionAttachment()`: returns true if this file belongs to the main doubt question.
 * - `isResponseAttachment()`: returns true if this file belongs to a doubt response.
 *
 * Indexes:
 * - `idx_da_doubt_id`: improves queries by doubt_id.
 * - `idx_da_response_id`: improves queries by response_id.
 *
 * Usage:
 * - Supports file attachments for doubts in a unified way, enabling the frontend
 *   to display question and response files consistently.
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