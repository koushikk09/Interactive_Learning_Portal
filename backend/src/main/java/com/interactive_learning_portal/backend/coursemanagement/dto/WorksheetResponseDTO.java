package com.interactive_learning_portal.backend.coursemanagement.dto;

import lombok.Data;

@Data
public class WorksheetResponseDTO {

    private Long id;
    private String title;
    private String fileUrl;
    private Long chapterId;
}