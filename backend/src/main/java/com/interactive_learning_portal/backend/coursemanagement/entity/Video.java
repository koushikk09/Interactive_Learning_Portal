package com.interactive_learning_portal.backend.coursemanagement.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "videos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Video {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(name = "video_url")
    private String videoUrl;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "display_order")
    private Integer displayOrder;

    @Column(name = "study_material_url")
    private String studyMaterialUrl;

    @ManyToOne
    @JoinColumn(name = "chapter_id")
    private Chapter chapter;
}