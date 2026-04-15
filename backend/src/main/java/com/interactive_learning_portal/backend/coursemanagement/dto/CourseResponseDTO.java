package com.interactive_learning_portal.backend.coursemanagement.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CourseResponseDTO {
    private Long id;
    private String title;
    private String description;
    private String thumbnailUrl;
    private BigDecimal price;
    private Integer validityDays;
    private Boolean isActive;
    private Integer enrollmentCount;

    // Keep existing ID fields
    private Long examId;
    private Long subjectId;
    private Long courseTypeId;
    private Long createdBy;
    private Long teacherId;

    // Add these name fields
    private String examName;
    private String subjectName;
    private String courseTypeName;
    private String teacherName;
}


