package com.interactive_learning_portal.backend.coursemanagement.dto;

import lombok.Data;

@Data
public class WorksheetRequestDTO {

    private String title;
    private String fileUrl;
    private Long chapterId;
}