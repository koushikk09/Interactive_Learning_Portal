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
public class AccuracyAnalysisDTO {

    // Reuses subject breakdown data — accuracy per subject
    private List<SubjectBreakdownDTO> subjectAccuracy;

    // Reuses difficulty breakdown data — accuracy per difficulty
    private List<DifficultyBreakdownDTO> difficultyAccuracy;
}
