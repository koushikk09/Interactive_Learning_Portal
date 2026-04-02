package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Data;

@Data
public class DoubtSearchDTO {
    private String searchTerm;
    private String status;
    private Long courseId;
    private Long subjectId;
    private String dateFrom;
    private String dateTo;
    private Integer page;
    private Integer size;
}