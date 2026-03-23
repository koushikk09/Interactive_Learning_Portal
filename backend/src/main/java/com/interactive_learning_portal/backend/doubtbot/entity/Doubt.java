/**
 * Entity representing a doubt/question submitted by a student.
 *
 * This entity is persisted in the "doubts" table and stores all information
 * related to a student's doubt, including its categorization, content, status,
 * attachments, and responses.
 *
 * Key fields:
 * 1. Identification & Ownership:
 *    - `id`: primary key of the doubt.
 *    - `studentId`: ID of the student who submitted the doubt.
 *      Resolved via StudentService; not a direct JPA foreign key.
 *
 * 2. Categorization:
 *    - `subjectId`: ID of the subject (resolved via SubjectService, plain Long FK).
 *    - `chapterId` and `topicId`: optional, for finer classification within the subject.
 *
 * 3. Content:
 *    - `title`: short descriptive title of the doubt.
 *    - `questionText`: detailed content of the doubt (TEXT column).
 *
 * 4. Status:
 *    - `status`: enum indicating current state of the doubt (OPEN, RESPONDED, RESOLVED).
 *    - `resolved`: boolean flag indicating if the doubt is resolved.
 *    - `resolvedAt`: timestamp when the doubt was resolved.
 *
 * 5. Attachments & Responses:
 *    - `attachments`: list of associated files for the doubt (one-to-many relationship).
 *    - `responses`: list of responses posted to this doubt (one-to-many relationship).
 *
 * 6. Auditing:
 *    - `createdAt`: automatically set creation timestamp.
 *    - `updatedAt`: automatically updated timestamp on changes.
 *
 * Relationships:
 * - One-to-many with `DoubtAttachment` and `DoubtResponse`.
 *
 * Usage:
 * - Serves as the core entity for doubts in the system.
 * - Supports both backend operations and DTO mappings for API responses.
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
@Table(name = "doubts")
@Data
public class Doubt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Plain Long FK — resolved via StudentService (no cross-module JPA)
    @Column(name = "student_id", nullable = false)
    private Long studentId;

    // Plain Long FK — resolved via SubjectService (no cross-module JPA)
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