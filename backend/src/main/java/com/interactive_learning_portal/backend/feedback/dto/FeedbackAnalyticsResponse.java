package com.interactive_learning_portal.backend.feedback.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Map;

@Data
@AllArgsConstructor
public class FeedbackAnalyticsResponse {

    private long totalFeedback;
    private Map<String, Long> countByType;    // e.g. {"COURSE": 12, "TEST": 5, ...}
    private Map<String, Long> countByStatus;  // e.g. {"UNDER_REVIEW": 8, "RESOLVED": 9, ...}
}   