package com.interactive_learning_portal.backend.performanceanalytics.dto.response.dashboard2;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

/**
 * Weak and strong chapter analysis.
 * Top 2 strong chapters (highest accuracy) and top 2 weak chapters (lowest accuracy).
 * topics = list of topic names inside that chapter as strings.
 * Computed from chapter_reports across all attempts for this student.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WeakStrongAnalysisDTO {

    private List<ChapterSummary> strongChapters;
    private List<ChapterSummary> weakChapters;

    /** One chapter entry with its topic names */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ChapterSummary {
        private String chapter;
        // Topic names as plain strings e.g. ["Motion in 1D", "Graphs"]
        private List<String> topics;
    }
}