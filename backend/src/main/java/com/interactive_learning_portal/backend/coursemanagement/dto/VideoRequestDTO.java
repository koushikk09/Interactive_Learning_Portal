package com.interactive_learning_portal.backend.coursemanagement.dto;

import lombok.Data;

@Data
public class VideoRequestDTO {

    private String title;
    private String videoUrl;
    private Integer durationSeconds;
    private Integer displayOrder;
    private Long chapterId;
}