package com.interactive_learning_portal.backend.doubtbot.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "DOUBT_ATTACHMENTS")
@Data
public class DoubtAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doubt_id", nullable = false)
    private Doubt doubt;

    @Column(length = 500, nullable = false)
    private String fileUrl;

    @Column(length = 100)
    private String fileType;

    private Integer fileSizeKb;

    private Boolean uploadedByStudent = true;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}