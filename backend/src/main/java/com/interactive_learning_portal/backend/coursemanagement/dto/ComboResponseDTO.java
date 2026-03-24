package com.interactive_learning_portal.backend.coursemanagement.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ComboResponseDTO {

    private Long id;
    private String title;
    private String description;
    private String thumbnailUrl;
    private BigDecimal price;
    private Integer validityDays;

    private String examName;
    private String courseTypeName;
    private String teacherName;

    private List<String> includedCourses;
}