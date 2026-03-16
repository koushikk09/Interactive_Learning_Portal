package com.interactive_learning_portal.backend.performanceanalytics.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TestReportResponse {

    // Test metadata block
    private TestInfoDTO testInfo;

    // Overall score, rank, accuracy block
    private SummaryDTO summary;

    // Per subject breakdown list
    private List<SubjectBreakdownDTO> subjects;

    // Easy/Medium/Hard distribution
    private List<DifficultyBreakdownDTO> difficultyDistribution;

    // Accuracy per subject and per difficulty
    private AccuracyAnalysisDTO accuracyAnalysis;

    // Time spent per subject in minutes
    private List<SubjectTimeDTO> subjectTimeAnalysis;

    // Bottom 2 chapters by weakness score
    private List<ChapterBreakdownDTO> weakChapters;

    // Top 2 chapters by strength score
    private List<ChapterBreakdownDTO> strongChapters;

    // ["ALL", "Physics", "Chemistry", ...] — for frontend filter dropdown
    private List<String> availableSubjects;
}
