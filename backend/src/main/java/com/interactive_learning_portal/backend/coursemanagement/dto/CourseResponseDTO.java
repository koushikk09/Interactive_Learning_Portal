package com.interactive_learning_portal.backend.coursemanagement.dto;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class CourseResponseDTO {

    private Long id;
    private String title;
    private String description;
    private String thumbnailUrl;
    private LocalDateTime publishedAt;
    private Long createdBy;
    private Integer enrollmentCount;
    private LocalDateTime createdAt;

    // Optional: show number of subjects instead of full list
    private Integer subjectCount;

    // Getters and Setters
}