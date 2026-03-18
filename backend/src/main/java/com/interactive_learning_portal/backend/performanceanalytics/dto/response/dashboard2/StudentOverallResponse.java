package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StudentOverallResponse {

    private StudentInfoDTO studentInfo;
    private KpisDTO kpis;
    private List<ScoreTrendPointDTO> scoreTrend;
    private BigDecimal scoreTrendAvg;
    private LeaderboardDTO leaderboard;
    private List<SubjectPerformanceDTO> subjectPerformance;
    private DifficultyDistributionDetailDTO difficultyDistribution;
    private AccuracyAnalysisD2DTO accuracyAnalysis;
    private List<SubjectTimeD2DTO> subjectTimeAnalysis;
    private List<TestAttemptRowDTO> testAttempts;
}