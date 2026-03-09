package com.interactive_learning_portal.backend.doubtmodule.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "doubt_response_attachments")
@Data
public class DoubtResponseAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "response_id", nullable = false)
    private DoubtResponse response;

    @Column(nullable = false)
    private String fileUrl;

    private String fileType;
    private Integer fileSizeKb;

    private LocalDateTime createdAt = LocalDateTime.now();
}