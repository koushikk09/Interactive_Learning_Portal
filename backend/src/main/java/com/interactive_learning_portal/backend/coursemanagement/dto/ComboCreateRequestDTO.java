package com.interactive_learning_portal.backend.coursemanagement.dto;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ComboCreateRequestDTO {
    private String title;
    private String description;
    private String thumbnailUrl;
    private BigDecimal price;
    private Integer validityDays;

    private Long examId;
    private Long courseTypeId;
    private Long teacherId;

    private List<Long> includedCourseIds;
}
