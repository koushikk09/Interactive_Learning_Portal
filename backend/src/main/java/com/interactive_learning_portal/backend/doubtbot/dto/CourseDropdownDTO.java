package com.interactive_learning_portal.backend.doubtbot.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class CourseDropdownDTO {
    private Long courseId;
    private String courseTitle;
    private String courseType; // DIRECT or BUNDLE
    private List<SubjectDropdownDTO> subjects;
}