package com.interactive_learning_portal.backend.performanceanalytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AtRiskStudentResponse {

    private Long studentId;
    private String studentName;
    private String avatarInitials;
    private String avatarColor;

    /** Average score across all tests for this teacher's course */
    private double averageScore;

    /** Number of tests attempted */
    private int testsAttempted;
}
