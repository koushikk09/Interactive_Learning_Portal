package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

/**
 * Root response for Dashboard 2 — Student Overall Analytics.
 * Used by both student and parent (parent validates access via PARENT_STUDENT_MAPPING).
 * dataContext tells frontend how many tests the aggregations are based on
 * e.g. "Based on your last 5 test attempts".
 * All subject-level data is dynamic — never hardcoded.
 * When subjectId filter active, scoreTrend shows subject marks instead of overall score.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StudentOverallResponse {
    private Long studentId;
    private String studentName;
    private Long courseId;
    private String courseName;
    // Dynamic context string e.g. "Based on your last 5 test attempts"
    private String dataContext;
    private MetricsDTO metrics;
    private ScoreTrendDTO scoreTrend;
    private List<SubjectPerformanceDTO> subjectPerformance;
    private DifficultyDistributionDetailDTO difficultyDistribution;
    private AccuracyAnalysisD2DTO accuracyAnalysis;
    private TimeAnalysisDTO timeAnalysis;
    private WeakStrongAnalysisDTO weakStrongAnalysis;
    private TestTrackingDTO testTracking;
}