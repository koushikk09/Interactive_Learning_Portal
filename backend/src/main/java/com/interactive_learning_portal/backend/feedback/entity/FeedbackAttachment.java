// Author name : Emireddy Roshini
// This entity represents attachments linked to a feedback
// It stores file details like URL, name, and type for each uploaded file
// Each attachment is linked to a Feedback using a many-to-one relationship
package com.interactive_learning_portal.backend.feedback.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "feedback_attachments",
        indexes = {
                @Index(name = "idx_attachment_feedback", columnList = "feedback_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class FeedbackAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "feedback_id", nullable = false)
    private Feedback feedback;

    /** Full URL path returned by FileStorageService e.g. /api/files/abc.jpg */
    @Column(name = "file_url", nullable = false, length = 500)
    private String fileUrl;

    /** Original filename shown in UI */
    @Column(name = "file_name", length = 255)
    private String fileName;

    /** MIME type e.g. image/jpeg, application/pdf */
    @Column(name = "file_type", length = 100)
    private String fileType;

    @Column(name = "uploaded_at", updatable = false)
    private LocalDateTime uploadedAt;

    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
    }
}