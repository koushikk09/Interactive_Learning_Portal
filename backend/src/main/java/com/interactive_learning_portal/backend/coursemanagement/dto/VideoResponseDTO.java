package com.interactive_learning_portal.backend.coursemanagement.dto;

import lombok.Data;

@Data
public class VideoResponseDTO {

    private Long id;
    private String title;
    private String videoUrl;
    private String studymaterialUrl;
    private Integer durationSeconds;
    private Integer displayOrder;
    private Long chapterId;
}