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

    private TestInfoDTO test;
    private SummaryDTO summary;
    private List<SubjectBreakdownDTO> subjects;

    // flat object {easy, medium, hard}
    private DifficultyDistributionDTO difficultyDistribution;

    private AccuracyAnalysisDTO accuracyAnalysis;
    private List<SubjectTimeDTO> subjectTimeAnalysis;

    // renamed from weakChapters/strongChapters
    private List<ChapterBreakdownDTO> weakTopics;
    private List<ChapterBreakdownDTO> strongTopics;

    private List<String> availableSubjects;
    // true = student has full course access, all subjects shown
    // false = student enrolled in one subject only
    private Boolean hasAllSubjects;

    // null if hasAllSubjects = true
    // subjectId of enrolled subject if hasAllSubjects = false
    private Long enrolledSubjectId;
}