package com.interactive_learning_portal.backend.coursemanagement.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class CourseRequestDTO {

    private String title;
    private String description;
    private String thumbnailUrl;
    private LocalDateTime publishedAt;
    private Long createdBy;

    // Getters and Setters
}
