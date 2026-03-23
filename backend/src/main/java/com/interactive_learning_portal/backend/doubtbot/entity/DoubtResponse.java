/**
 * Entity representing a response to a doubt/question.
 *
 * Table: "doubt_responses"
 *
 * Key concepts:
 * - Stores all responses submitted by teachers or students for a specific doubt.
 * - Tracks metadata such as helpfulness, read status, and related resources.
 *
 * Fields:
 * 1. Identification & Ownership:
 *    - `id`: primary key of the response.
 *    - `doubt`: many-to-one relationship linking this response to its parent doubt.
 *    - `responderId`: stores either teacher.id or student.id depending on `responderRole`.
 *      Resolved at the service layer; no cross-module JPA foreign key.
 *    - `responderRole`: enum indicating if the responder is a TEACHER or STUDENT.
 *
 * 2. Related Resources:
 *    - `relatedVideoId`: optional reference to a video relevant to this response.
 *    - `relatedTopicId`: optional reference to a topic relevant to this response.
 *
 * 3. Content:
 *    - `responseText`: main content of the response (TEXT column, required).
 *
 * 4. Status & Feedback:
 *    - `isHelpful`: boolean indicating whether the student marked this response as helpful.
 *    - `isRead`: true once the student has opened this doubt; only counts TEACHER responses.
 *
 * 5. Attachments:
 *    - `attachments`: one-to-many relationship to `DoubtAttachment` entities associated with this response.
 *
 * 6. Auditing:
 *    - `createdAt`: timestamp when the response was created.
 *    - `updatedAt`: timestamp when the response was last updated.
 *
 * Usage:
 * - Supports backend operations and DTO mappings for API responses.
 * - Enables tracking of student-teacher interactions, resources, and feedback per doubt.
 */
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

    /**
     * Stores teacher.id OR student.id depending on responderRole.
     * Resolved at service layer — no cross-module JPA FK.
     */
    @Column(name = "responder_id", nullable = false)
    private Long responderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "responder_role", nullable = false)
    private ResponderRole responderRole;

    // Optional: teacher can reference a specific video
    @Column(name = "related_video_id")
    private Long relatedVideoId;

    // Optional: teacher can reference a specific topic
    @Column(name = "related_topic_id")
    private Long relatedTopicId;

    @Column(name = "response_text", columnDefinition = "TEXT", nullable = false)
    private String responseText;

    // Student can rate teacher's response
    @Column(name = "is_helpful")
    private Boolean isHelpful;

    // true once student opens the doubt — only counts TEACHER responses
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