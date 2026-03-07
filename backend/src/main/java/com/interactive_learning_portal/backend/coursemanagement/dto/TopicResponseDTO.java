package com.interactive_learning_portal.backend.coursemanagement.dto;

import lombok.Data;

@Data
public class TopicResponseDTO {

    private Long id;
    private String name;
    private Integer displayOrder;
    private Long subjectId;
}