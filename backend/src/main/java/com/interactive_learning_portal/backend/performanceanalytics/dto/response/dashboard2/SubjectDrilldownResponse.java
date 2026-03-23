package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SubjectDrilldownResponse {
    private SubjectInfoDTO subjectInfo;
    private List<SubjectScoreTrendDTO> scoreTrend;
    private DifficultyDistributionDetailDTO difficultyDistribution;
    private SectionBreakdownDTO sectionBreakdown;
    private List<ChapterPerformanceDTO> chapterPerformance;
}