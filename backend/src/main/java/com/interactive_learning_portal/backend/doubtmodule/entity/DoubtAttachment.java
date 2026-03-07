package com.interactive_learning_portal.backend.doubtmodule.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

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

    /** Relative URL served by /api/doubts/files/download/{filename} */
    @Column(nullable = false)
    private String fileUrl;

    private String fileType;
    private Integer fileSizeKb;

    private LocalDateTime createdAt = LocalDateTime.now();
}