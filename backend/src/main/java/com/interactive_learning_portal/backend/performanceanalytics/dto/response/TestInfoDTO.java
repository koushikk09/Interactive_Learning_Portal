package com.interactive_learning_portal.backend.performanceanalytics.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TestInfoDTO {
    private Long attemptId;
    private Long testId;
    private String testName;
    private Long examId;
    private String examName;
    private Long courseId;
    private String courseName;
    private String submittedAt;
    private Integer durationMinutes;
}
