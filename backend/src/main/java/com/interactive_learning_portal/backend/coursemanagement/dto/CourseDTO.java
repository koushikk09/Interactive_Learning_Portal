package com.interactive_learning_portal.backend.coursemanagement.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CourseDTO {
    private Long id;
    private String title;
    private String description;
    private String thumbnailUrl;
    private BigDecimal price;
    private Integer validityDays;
    private Boolean isActive;
    private Integer enrollmentCount;
    private String examName;       // from exam relationship
    private String subjectName;    // from subject relationship
    private String courseTypeName; // from courseType relationship
    private String teacherName;    // from teacher -> user
}
