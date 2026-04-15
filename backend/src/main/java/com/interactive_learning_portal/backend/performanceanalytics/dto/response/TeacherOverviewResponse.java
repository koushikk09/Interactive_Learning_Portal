package com.interactive_learning_portal.backend.performanceanalytics.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherOverviewResponse {

    private long totalStudents;
    private long totalStudentsChangeThisMonth;

    private long liveClassesThisWeek;
    private long liveClassesChangeThisWeek;

    private long topicsCovered;
    private long topicsChangeThisMonth;

    private long doubtsSolved;
    private long doubtsSolvedChangeThisWeek;

    private long pendingDoubts;
}
