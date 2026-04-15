package com.interactive_learning_portal.backend.performanceanalytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopPerformerResponse {

    private int rank;
    private Long studentId;
    private String studentName;
    private String avatarInitials;
    private String avatarColor;

    /** Best/average score used for ranking */
    private double score;
}
