package com.interactive_learning_portal.backend.coursemanagement.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VideoRequestDTO {

    private String title;
    private String description;
    private String videoUrl;
    private String thumbnailUrl;
    private Integer durationSeconds;
    private Integer displayOrder;
    private Boolean isDemo;
    private Boolean isActive;
    private String status;
    private Long teacherId;
    private Long topicId;
}