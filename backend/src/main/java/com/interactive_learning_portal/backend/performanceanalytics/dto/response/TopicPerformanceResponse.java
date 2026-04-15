package com.interactive_learning_portal.backend.performanceanalytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopicPerformanceResponse {

    private Long chapterId;
    private String chapterName;
    private String subjectName;

    /** Number of students who attempted questions from this chapter */
    private int studentCount;

    /** Average accuracy across all students for this chapter (0-100) */
    private double averageAccuracy;
}
