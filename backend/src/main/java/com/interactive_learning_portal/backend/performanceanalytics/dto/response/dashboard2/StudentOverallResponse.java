package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

/**
 * Root response for Dashboard 2 — Student Overall Analytics.
 * Used by both STUDENT and PARENT roles.
 * All sections use last 5 attempts except metrics.rank and leaderboard
 * which use the last attempted test only.
 * subjectAccuracy, difficultyAccuracy, subjectTime are flat at root
 * — not nested inside wrappers, matching frontend contract exactly.
 */
@Data @NoArgsConstructor @AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StudentOverallResponse {

    private Long studentId;
    private String studentName;
    private Long courseId;
    private String courseName;
    private String dataContext;

    private MetricsDTO metrics;
    private ScoreTrendDTO scoreTrend;
    private LeaderboardResponseDTO leaderboard;

    private List<SubjectPerformanceDTO> subjectPerformance;
    private DifficultyDistributionDetailDTO difficultyDistribution;

    // Flat at root — not inside accuracyAnalysis wrapper
    private List<AccuracyAnalysisD2DTO.SubjectAccuracy> subjectAccuracy;
    private List<AccuracyAnalysisD2DTO.DifficultyAccuracy> difficultyAccuracy;

    // Flat at root — not inside timeAnalysis wrapper
    private List<TimeAnalysisDTO.SubjectTime> subjectTime;

    // Chapter name only — "Physics: Kinematics" for ALL tab
    // Just "Kinematics" for subject tab
    private List<WeakStrongAnalysisDTO.ChapterSummary> strongChapters;
    private List<WeakStrongAnalysisDTO.ChapterSummary> weakChapters;

    private TestTrackingDTO testTracking;
}